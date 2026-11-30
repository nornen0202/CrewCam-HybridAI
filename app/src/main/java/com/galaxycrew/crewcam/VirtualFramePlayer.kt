package com.galaxycrew.crewcam

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.FrameLayout
import java.io.File
import kotlin.math.roundToInt

/** One decoder and clock. Both windows draw the same texture update. */
internal class VirtualFramePlayer(
    context: Context,
    private val source: File,
    private val views: List<PlaybackView>,
    private val maxRasterWidth: Int,
    private val overlayLabels: Boolean = false,
) : FrameLayout(context), TextureView.SurfaceTextureListener {
    private val texture = TextureView(context)
    private val composition = object : View(context) {
        override fun onDraw(canvas: Canvas) = drawViews(canvas)
    }
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val type = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xfff0f4ed.toInt()
        textSize = 14 * resources.displayMetrics.scaledDensity
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
    }
    private val plate = Paint().apply { color = 0xe313201b.toInt() }
    private val gap = 6f * resources.displayMetrics.density
    private val targets = Array(views.size) { RectF() }
    private var output: Surface? = null
    private var decoder: MediaPlayer? = null
    private var still: Bitmap? = null
    private var raster: Bitmap? = null
    private var rasterAvailable = false
    private var wantsPlayback = false
    private var prepared = false
    private var position = 0
    var first = -1
        private set
    var latest = -1
        private set
    var updates = 0
        private set
    var onTime: (Int, Int) -> Unit = { _, _ -> }
    var onEnd: (Int) -> Unit = {}
    var onError: () -> Unit = {}

    init {
        setBackgroundColor(Color.BLACK)
        texture.surfaceTextureListener = this
        addView(texture, LayoutParams(-1, -1))
        composition.setBackgroundColor(Color.BLACK)
        composition.contentDescription = views.joinToString(" and ") { it.label }
        composition.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        addView(composition, LayoutParams(-1, -1))
    }

    fun poster(image: Bitmap) {
        still?.recycle()
        still = image
        composition.invalidate()
    }

    fun play() {
        releaseDecoder()
        wantsPlayback = true
        position = 0
        rasterAvailable = false
        composition.invalidate()
        latest = -1
        first = -1
        updates = 0
        texture.surfaceTexture?.takeIf { texture.isAvailable }?.let(::attachDecoder)
    }

    fun stop() {
        wantsPlayback = false
        releaseDecoder()
        position = 0
        rasterAvailable = false
        composition.invalidate()
    }

    private fun attachDecoder(surfaceTexture: SurfaceTexture) {
        if (!wantsPlayback || decoder != null) return
        try {
            val surface = Surface(surfaceTexture)
            output = surface
            val player = MediaPlayer()
            decoder = player
            player.setDataSource(source.path)
            player.setSurface(surface)
            player.setVolume(0f, 0f)
            player.setOnPreparedListener {
                val w = maxOf(2, it.videoWidth)
                val h = maxOf(2, it.videoHeight)
                val scale = minOf(1f, maxRasterWidth.toFloat() / maxOf(w, h))
                raster?.recycle()
                raster = Bitmap.createBitmap(
                    maxOf(1, (w * scale).roundToInt()), maxOf(1, (h * scale).roundToInt()), Bitmap.Config.ARGB_8888,
                )
                rasterAvailable = false
                prepared = true
                it.start()
            }
            player.setOnCompletionListener {
                wantsPlayback = false
                val duration = it.duration
                releaseDecoder()
                onEnd(duration)
            }
            player.setOnErrorListener { _, _, _ ->
                stop()
                onError()
                true
            }
            player.prepareAsync()
        } catch (_: Exception) {
            stop()
            onError()
        }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) = attachDecoder(surface)

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) = Unit

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
        if (!prepared) return
        val image = raster ?: return
        val player = decoder ?: return
        val current = player.currentPosition
        if (current == latest) return
        texture.getBitmap(image)
        rasterAvailable = true
        position = current
        if (first < 0) first = current
        latest = current
        updates++
        composition.invalidate()
        onTime(current, player.duration)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        releaseDecoder()
        return true
    }

    override fun onDetachedFromWindow() {
        stop()
        still?.recycle()
        still = null
        raster?.recycle()
        raster = null
        super.onDetachedFromWindow()
    }

    private fun releaseDecoder() {
        prepared = false
        decoder?.release()
        decoder = null
        output?.release()
        output = null
    }

    private fun drawViews(canvas: Canvas) {
        val image = if (rasterAvailable) raster else still
        if (image == null || composition.width <= gap || composition.height == 0) return
        val crops = views.map { it.crop(image.width, image.height, if (rasterAvailable) position else 0) }
        val boxes = fitPlaybackViews(composition.width, composition.height, gap,
            crops.map { it.width() to it.height() }, adjacent = overlayLabels)
        for ((index, crop) in crops.withIndex()) {
            val (left, top, width, height) = boxes[index]
            val frame = targets[index]
            frame.set(left, top, left + width, top + height)
            canvas.drawBitmap(image, crop, frame, brush)
            if (overlayLabels) drawCaption(canvas, views[index].label, frame)
        }
    }

    private fun drawCaption(canvas: Canvas, label: String, frame: RectF) {
        val inset = gap
        val left = frame.left + inset
        val bottom = frame.bottom - inset
        val width = minOf(type.measureText(label) + inset * 2f, frame.width() - inset * 2f)
        val height = type.fontSpacing + inset
        canvas.drawRoundRect(left, bottom - height, left + width, bottom, 5f, 5f, plate)
        canvas.save()
        canvas.clipRect(left, bottom - height, left + width, bottom)
        canvas.drawText(label, left + inset, bottom - inset / 2f - type.descent(), type)
        canvas.restore()
    }
}
