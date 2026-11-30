package com.galaxycrew.crewcam

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Rational
import android.view.OrientationEventListener
import android.view.Surface
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.UseCase
import androidx.camera.core.ViewPort
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.doOnLayout
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import java.io.File

internal data class Original(val run: String, val name: String, val uri: Uri,
                             val durationMs: Long, val bytes: Long)

internal class PhoneCamera(private val context: Context, private val owner: LifecycleOwner,
                          val preview: PreviewView, private val note: (String) -> Unit,
                          private val viewportChanged: () -> Unit,
                          private val captureSize: () -> Pair<Int, Int>,
                          private val zoomChanged: (Float, Boolean, Boolean) -> Unit,
                          private val finished: (Original?) -> Unit) {
    private data class Viewport(val width: Int, val height: Int, val display: Int, val rotation: Int)
    private val main = ContextCompat.getMainExecutor(context)
    private val displayManager = context.getSystemService(DisplayManager::class.java)
    private val viewportRefresh = Runnable(::refreshViewport)
    private var requestedViewport: Viewport? = null
    private var activeViewport: Viewport? = null
    private var captureRequested = false
    private var tracking = false
    private var gravityRotation: Int? = null
    private val orientation = object : OrientationEventListener(context) {
        override fun onOrientationChanged(degrees: Int) {
            gravityRotation = CameraRotation.fromGravity(degrees)
        }
    }
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayChanged(displayId: Int) {
            if (preview.display?.displayId == displayId) updateViewport()
        }
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
    }
    private var camera: Camera? = null
    private var bound = emptyList<UseCase>()
    private var refreshAfterRecording = false
    private var bindingGeneration = 0
    private var video: VideoCapture<Recorder>? = null
    private var recording: Recording? = null
    private var pending: CompletableDeferred<Frame>? = null
    private var lastSensor = 0L
    private var barrier = 0L
    private var skip = 0
    val canWiden get() = camera?.cameraInfo?.zoomState?.value?.let { it.zoomRatio > it.minZoomRatio + .05f } == true
    val isRecording get() = recording != null

    init {
        preview.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        preview.scaleType = PreviewView.ScaleType.FIT_CENTER
        preview.addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) updateViewport()
        }
    }

    private fun onImage(image: ImageProxy) {
        try {
            val timestamp = image.imageInfo.timestamp
            lastSensor = maxOf(lastSensor, timestamp)
            val waiter = pending ?: return
            if (activeViewport != currentViewport()) return
            if (timestamp <= barrier || ++skip < 3) return
            val raw = image.toBitmap()
            val rect = image.cropRect
            val scale = minOf(1f, 640f / maxOf(rect.width(), rect.height()))
            val transform = Matrix().apply {
                setScale(scale, scale)
                postRotate(image.imageInfo.rotationDegrees.toFloat())
            }
            val framed = Bitmap.createBitmap(raw, rect.left, rect.top, rect.width(), rect.height(), transform, true)
            if (raw !== framed) raw.recycle()
            pending = null
            waiter.complete(Frame(framed, timestamp, "live camera"))
        } catch (e: Exception) {
            pending?.completeExceptionally(e)
            pending = null
        } finally {
            image.close()
        }
    }

    fun startTracking() {
        if (tracking) return
        tracking = true
        displayManager?.registerDisplayListener(displayListener, Handler(Looper.getMainLooper()))
        if (orientation.canDetectOrientation()) orientation.enable()
        updateViewport()
    }

    fun stopTracking() {
        if (!tracking) return
        tracking = false
        orientation.disable()
        gravityRotation = null
        displayManager?.unregisterDisplayListener(displayListener)
        preview.removeCallbacks(viewportRefresh)
    }

    fun bind() {
        captureRequested = true
        preview.doOnLayout { updateViewport() }
    }

    fun updateViewport() {
        if (!captureRequested || !tracking) return
        preview.removeCallbacks(viewportRefresh)
        preview.post(viewportRefresh)
    }

    private fun currentViewport(): Viewport? {
        val display = preview.display ?: return null
        val (width, height) = captureSize()
        if (width == 0 || height == 0) return null
        return Viewport(width, height, display.displayId, display.rotation)
    }

    private fun refreshViewport() {
        val target = currentViewport() ?: return
        if (target == requestedViewport) return
        if (isRecording) { refreshAfterRecording = true; return }
        @android.annotation.SuppressLint("WrongConstant") val viewport = ViewPort.Builder(Rational(target.width, target.height), target.rotation)
            .setScaleType(ViewPort.FILL_CENTER)
            .setLayoutDirection(preview.layoutDirection) // View supplies the resolved LTR or RTL direction.
            .build()
        if (requestedViewport != null) viewportChanged()
        requestedViewport = target
        activeViewport = null
        val generation = ++bindingGeneration
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
                try {
                    val provider = future.get()
                    if (owner.lifecycle.currentState == androidx.lifecycle.Lifecycle.State.DESTROYED || generation != bindingGeneration) return@addListener
                    if (target != currentViewport()) {
                        requestedViewport = null
                        updateViewport()
                        return@addListener
                    }
                    val zoom = camera?.cameraInfo?.zoomState?.value?.zoomRatio
                    if (bound.isNotEmpty()) {
                        camera?.cameraInfo?.zoomState?.removeObservers(owner)
                        provider.unbind(*bound.toTypedArray())
                        camera = null; video = null; bound = emptyList()
                    }
                    val live = Preview.Builder().setTargetRotation(target.rotation).build()
                    live.setSurfaceProvider(preview.surfaceProvider)
                    val recorder = Recorder.Builder().setQualitySelector(QualitySelector.fromOrderedList(
                        listOf(Quality.HD, Quality.FHD), FallbackStrategy.lowerQualityOrHigherThan(Quality.HD))).build()
                    val capture = VideoCapture.withOutput(recorder)
                    capture.targetRotation = target.rotation
                    val analyzer = ImageAnalysis.Builder().setTargetRotation(target.rotation)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                    analyzer.setAnalyzer(main, ::onImage)
                    val group = UseCaseGroup.Builder().setViewPort(viewport).addUseCase(live).addUseCase(capture).addUseCase(analyzer)
                    val liveCamera = provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, group.build())
                    camera = liveCamera
                    if (zoom != null) liveCamera.cameraControl.setZoomRatio(zoom)
                    liveCamera.cameraInfo.zoomState.observe(owner) { state ->
                        zoomChanged(state.zoomRatio, state.zoomRatio > state.minZoomRatio + .001f,
                            state.zoomRatio < state.maxZoomRatio - .001f)
                    }
                    bound = listOf(live, capture, analyzer)
                    video = capture
                    activeViewport = target
                } catch (e: Exception) {
                    requestedViewport = null
                    note("Camera could not start · " + e.javaClass.simpleName)
                }
        }, main)
    }

    suspend fun nextFrame(): Frame {
        check(camera != null && activeViewport != null && activeViewport == currentViewport() && pending == null) { "Camera is not ready" }
        val waiter = CompletableDeferred<Frame>()
        pending = waiter
        barrier = lastSensor
        skip = 0
        try { return withTimeout(5500) { waiter.await() } }
        finally { if (pending === waiter) pending = null }
    }

    fun zoom(factor: Float) {
        val state = camera?.cameraInfo?.zoomState?.value ?: return
        camera?.cameraControl?.setZoomRatio((state.zoomRatio * factor).coerceIn(state.minZoomRatio, state.maxZoomRatio))
    }

    fun record(run: String, role: String) {
        recording?.let { it.stop(); return }
        val capture = video ?: return note("Wait for the camera preview.")
        if (activeViewport != currentViewport()) return note("Wait for the camera preview.")
        val display = preview.display?.rotation ?: Surface.ROTATION_0
        capture.targetRotation = CameraRotation.recordingTarget(display, gravityRotation)
        val name = "CrewCam-" + run.take(8) + "-" + role + "-" + System.currentTimeMillis() + ".mp4"
        var legacy: File? = null
        val prepare = if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CrewCam")
            }
            capture.output.prepareRecording(context, MediaStoreOutputOptions.Builder(context.contentResolver,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI).setContentValues(values).build())
        } else {
            val dir = File(context.getExternalFilesDir(null), "originals").apply { mkdirs() }
            val file = File(dir, name)
            legacy = file
            capture.output.prepareRecording(context, FileOutputOptions.Builder(file).build())
        }
        recording = prepare.start(main) { event ->
            when (event) {
                is VideoRecordEvent.Start -> note("Recording the original on this phone.")
                is VideoRecordEvent.Finalize -> {
                    recording = null
                    val uri = legacy?.let { FileProvider.getUriForFile(context, context.packageName + ".files", it) }
                        ?: event.outputResults.outputUri
                    val bytes = if (!event.hasError() && uri != Uri.EMPTY) runCatching {
                        context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
                    }.getOrDefault(0L) else 0L
                    val duration = event.recordingStats.recordedDurationNanos / 1_000_000
                    if (bytes > 0 && duration > 0) finished(Original(run, name, uri, duration, bytes))
                    else { note("Recording did not finalize. Start a new take."); finished(null) }
                    if (refreshAfterRecording) { refreshAfterRecording = false; updateViewport() }
                }
            }
        }
    }
    fun close() {
        stopTracking()
        bindingGeneration++
        refreshAfterRecording = false
        recording?.stop()
        pending?.cancel()
        pending = null
    }
}
