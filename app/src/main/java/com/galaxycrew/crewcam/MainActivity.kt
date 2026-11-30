package com.galaxycrew.crewcam

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class MainActivity : ComponentActivity() {
    private lateinit var ui: CaptureScreen
    private lateinit var camera: PhoneCamera
    private lateinit var room: Room
    private lateinit var inference: HybridInference
    private var work: Job? = null
    private var checkSeconds = 0L
    private var route = Route.PRIVATE
    private var receipt = ""
    private var lastOriginal: Uri? = null
    private var savedFile = ""
    private var pendingCrew: Pair<Int, String>? = null
    private var pairing: AlertDialog? = null
    private var picker: PhotoPicker? = null
    private var selection: AppearanceReference? = null
    private var picking: Job? = null
    private var details = ""
    private var needsNewReference = false
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val pending = pendingCrew
        pendingCrew = null
        if (pending != null && nearbyPermissions().all(::granted)) room.configure(pending.first, pending.second)
        else if (pending != null) ui.message.text = "Nearby access is needed to connect two cameras."
        else if (granted(Manifest.permission.CAMERA)) { camera.bind(); render() }
        else ui.message.text = "Allow camera access to check a live frame. Sample checks also work."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG && intent.hasExtra("sample_check")) {
            startActivity(Intent(this, SampleActivity::class.java).putExtra("sample_check", intent.getIntExtra("sample_check", -1)))
            finish(); return
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        ui = CaptureScreen(this)
        setContentView(ui.root)
        val journal = RunJournal(this)
        inference = HybridInference(journal::append)
        room = Room({ id,count,h -> NearbyStarTransport(this,id,count,h.connection,h.connectedCameras,h.message,h.status,h.authenticate,h.clearAuthentication) },
            journal::append, ::render, { work?.cancel(); work = null; receipt = ""; details = "" },
            { resetSelection(); ui.stepBack.isChecked=false }) { peer, digits, reply ->
            pairing?.dismiss()
            pairing = AlertDialog.Builder(this).setTitle("Pair with camera " + peer + "?")
                .setMessage("Confirm that both phones show " + digits + ".")
                .setPositiveButton("Codes match") { _, _ -> reply(true) }
                .setNegativeButton("Reject") { _, _ -> reply(false) }
                .setOnCancelListener { reply(false) }.show()
        }
        val collapse = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = ui.setSheetOpen(false)
        }
        onBackPressedDispatcher.addCallback(this, collapse)
        ui.onSheetChanged = { open ->
            collapse.isEnabled = open
            render()
        }
        ui.setSheetOpen(savedInstanceState?.getBoolean("direction_sheet") == true)
        camera = PhoneCamera(this, this, ui.preview, { ui.message.text = it; ui.setRecording(camera.isRecording) },
            ::invalidateViewport, { ui.captureWidth to ui.captureHeight }, ui::setZoom) { original ->
            if (original != null) { lastOriginal = original.uri; savedFile = original.name; room.saved(original) }
            render()
        }
        ui.team.setOnClickListener { chooseCrew() }
        ui.settings.setOnClickListener { ui.showSettings() }
        ui.firstFinish.setOnClickListener {
            ui.closeSettings()
            startActivity(Intent(this, FirstFinishActivity::class.java))
        }
        ui.rehearsal.setOnClickListener {
            if (work?.isActive != true && !camera.isRecording) {
                ui.closeSettings()
                startActivity(Intent(this, RehearsalActivity::class.java))
            }
        }
        ui.enableCamera.setOnClickListener { permissions.launch(arrayOf(Manifest.permission.CAMERA)) }
        ui.route.setOnClickListener { chooseRoute() }
        ui.sample.setOnClickListener {
            if (work?.isActive != true && !camera.isRecording) {
                ui.closeSettings()
                startActivity(Intent(this, SampleActivity::class.java))
            }
        }
        ui.zoomIn.setOnClickListener { camera.zoom(1.35f) }
        ui.zoomOut.setOnClickListener { camera.zoom(1 / 1.35f) }
        ui.pick.setOnClickListener { selectPhoto() }
        ui.subject.doAfterTextChanged { text ->
            if(room.camera=="A" && selection!=null && selection?.subject!=text.toString().trim()) { resetSelection(); render() }
        }
        ui.clear.setOnClickListener { resetSelection(); render() }
        ui.share.setOnClickListener { choosePhotoSharing() }
        ui.details.setOnClickListener {
            val rows=room.shots.map { (id,s) -> "Camera "+id+" · sensor "+s.view.frame+" · "+s.view.source }
            AlertDialog.Builder(this).setTitle("Check details")
                .setMessage((listOf("Run "+room.run,"Round "+room.round)+rows+details).filter{it.isNotBlank()}.joinToString("\n"))
                .setPositiveButton("Close",null).show()
        }
        ui.decline.setOnClickListener { room.failure("This camera stopped the framing check. Start a new check when the crew is ready.") }
        ui.check.setOnClickListener { ui.finishEditing(); action() }
        ui.record.setOnClickListener {
            runCatching { camera.record(room.run, room.camera) }.onFailure { ui.message.text = "Could not open a recording." }
            render()
        }
        ui.play.setOnClickListener { lastOriginal?.let { uri ->
            ui.closeSettings()
            runCatching { startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "video/mp4").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) }
                .onFailure { ui.message.text = "Open the original in Movies/CrewCam." }
        } }
        render()
        if (granted(Manifest.permission.CAMERA)) camera.bind()
    }

    private fun action() {
        if (work?.isActive == true || picking?.isActive == true || picker != null || needsNewReference) return
        if (!granted(Manifest.permission.CAMERA)) { permissions.launch(arrayOf(Manifest.permission.CAMERA)); return }
        if (room.needsFrame) {
            if (room.camera=="A") observe() else {
                AlertDialog.Builder(this).setTitle("Confirm on camera "+room.camera)
                    .setMessage("Is "+room.subject+" visible in this camera’s own view?")
                    .setPositiveButton("I see it · check") { _,_ -> observe() }
                    .setNeutralButton("Select in photo") { _,_ -> selectPhoto() }
                    .setNegativeButton("Cancel",null).show()
            }
            return
        }
        if (room.offer != null && !room.accepted) { room.accept(); return }
        if (room.accepted && !room.done) { room.ready(); return }
        if (room.leader?.let { it.phase == Phase.ASSIGNED && it.done == it.cameras.toSet() } == true) {
            room.fresh(); observe(); return
        }
        if (room.camera == "A" && !camera.isRecording) {
            val subject = ui.subject.text.toString().trim()
            if (subject.isBlank()) { ui.showSubjectError("Enter a visible subject."); return }
            room.begin(subject); observe()
        }
    }

    private fun observe() {
        val run = room.run; val round = room.round; val target = room.subject
        val cameraName = room.camera; val policy = route
        val ref=selection?.takeIf { it.subject==target }
        work = lifecycleScope.launch {
            val self = coroutineContext[Job]
            val started = SystemClock.elapsedRealtime()
            checkSeconds = 0
            // Only the button text changes each second; the status message is a live region and stays put.
            val ticker = launch {
                while (true) {
                    delay(1000)
                    if (work !== self) break
                    checkSeconds = (SystemClock.elapsedRealtime() - started) / 1000
                    ui.check.text = checkingLabel()
                }
            }
            try {
                ui.check.isEnabled = false; ui.route.isEnabled = false
                ui.message.text = "Checking a fresh camera frame…"
                val frame = camera.nextFrame()
                val checkedAt=System.currentTimeMillis()
                val thumb=CrewPhoto.thumbnail(frame.bitmap)
                val reading = try {
                    withTimeout(110_000) { inference.observe(run, round, cameraName, target, frame, policy, reference=ref) }
                } finally { frame.bitmap.recycle() }
                if (room.run != run || room.round != round || !room.needsFrame) return@launch
                val data = reading.receipt
                val model = if (data.getString("source") == "ON_DEVICE") data.optString("local_model") else data.optString("response_model")
                val retry = if (data.has("retry_of")) " · format retry" else ""
                receipt = reading.grounding.evidence + " · " + data.getString("source") + " · " + model + " · " + data.getLong("sdk_ms") + " ms" + retry
                details=if(ref!=null) "Selected by "+ref.method+" · reference "+ref.sensor+"\nMatched on new full frame "+frame.timestamp+
                    " · "+data.getInt("image_width")+" × "+data.getInt("image_height")+
                    "\nReference point "+data.getInt("reference_x")+", "+data.getInt("reference_y")+" / 1000" else "Named subject · full frame "+frame.timestamp
                room.submitFrame(CheckedShot(CameraView(frame.timestamp, reading.grounding.framing, reading.grounding.tightenSafe,
                    camera.canWiden || ui.stepBack.isChecked, data.getString("source"), data.getLong("sdk_ms"), reading.grounding.issue),checkedAt,thumb))
            } catch (e: TimeoutCancellationException) {
                if (room.run == run && room.round == round) room.failure("The frame check timed out. Check the camera and model, then retry.")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                if (room.run == run && room.round == round) room.failure(checkError(e))
            } finally {
                ticker.cancel()
                if (work === coroutineContext[Job]) { checkSeconds = 0; work = null; render() }
            }
        }
        render()
    }

    private fun checkingLabel() = if (checkSeconds > 0) "Checking… $checkSeconds s" else "Checking…"

    private fun dismissPicker() {
        picking?.cancel()
        picking = null
        picker?.dismiss()
        picker = null
    }
    private fun resetSelection() {
        dismissPicker()
        selection = null
        needsNewReference = false
    }
    private fun selectPhoto() {
        if(work?.isActive==true || picking?.isActive==true || picker!=null || camera.isRecording) return
        if(!granted(Manifest.permission.CAMERA)) { permissions.launch(arrayOf(Manifest.permission.CAMERA)); return }
        fun currentSubject() = (if (room.camera == "A") ui.subject.text.toString() else room.subject).trim()
        val name = currentSubject()
        if(name.isBlank()) { ui.showSubjectError("Name the subject first."); return }
        picking=lifecycleScope.launch {
            try {
                val frame = camera.nextFrame()
                if (name != currentSubject() || camera.isRecording) {
                    frame.bitmap.recycle()
                    return@launch
                }
                val photo = PhotoPicker(this@MainActivity, frame, name, inference::photoCandidates) { reference ->
                    if (name == currentSubject()) {
                        selection = reference
                        needsNewReference = false
                        render()
                    }
                }
                picker = photo
                photo.show {
                    if (picker === photo) picker = null
                    render()
                }
            } catch(e:CancellationException){ throw e }
            catch(e:Exception){ ui.message.text="The camera could not freeze a frame. Try again." }
            finally {
                if (picking === coroutineContext[Job]) {
                    picking = null
                    render()
                }
            }
        }
    }
    private fun choosePhotoSharing() {
        if(room.camera=="A") {
            AlertDialog.Builder(this).setTitle("Checked photos")
                .setMessage("Camera A’s check photo stays on this phone. Each paired camera can send its own small check photo to the lead over Nearby. Framing results work with photos off. Cloud analysis is a separate setting on each phone.")
                .setPositiveButton("Close",null).show()
        } else {
            AlertDialog.Builder(this).setTitle("Share this camera’s check photo?")
                .setMessage("Send a small still from each framing check to the paired lead phone over Nearby. With photos off, the lead receives framing and timing only. Cloud analysis is controlled separately.")
                .setPositiveButton("Share with lead") { _,_ -> room.setPhotoSharing(true) }
                .setNeutralButton("Photos off") { _,_ -> room.setPhotoSharing(false) }
                .setNegativeButton("Cancel",null).show()
        }
    }

    private fun render() {
        if (!::room.isInitialized || !::camera.isInitialized) return
        val busy = work?.isActive == true
        val cameraAllowed = granted(Manifest.permission.CAMERA)
        ui.setCameraAccess(cameraAllowed)
        ui.rehearsal.isEnabled=!busy && !camera.isRecording
        ui.firstFinish.isEnabled = !busy && !camera.isRecording
        val host = room.camera == "A"
        val name=(if(host) ui.subject.text.toString() else room.subject).trim()
        val ref=selection?.takeIf { it.subject==name }
        ui.pick.text=if(ref==null && !needsNewReference) "Select in photo" else "Reselect in photo"
        ui.pick.isEnabled = !busy && !camera.isRecording && (host || room.subject.isNotBlank())
        ui.clear.visibility=if(selection!=null || needsNewReference) View.VISIBLE else View.GONE
        ui.clear.isEnabled=!busy
        ui.reference.text=if(needsNewReference) "Camera view changed. Reselect in this view, or clear the reference." else
            ref?.let { "Photo reference · "+it.method+" · camera "+room.camera } ?: ""
        ui.reference.visibility=if(ref!=null || needsNewReference) View.VISIBLE else View.GONE
        ui.share.visibility=if(room.size>1) View.VISIBLE else View.GONE
        ui.share.isEnabled=true
        ui.share.text=when { host -> "Crew photos"; room.sharePhotos -> "Crew photo on"; else -> "Crew photo off" }
        ui.details.visibility=if(room.shots.isNotEmpty()) View.VISIBLE else View.GONE
        ui.stepBack.visibility=if(room.size>1) View.VISIBLE else View.GONE
        ui.stepBack.isEnabled=!busy
        val showBoard = room.size > 1 || room.shots.isNotEmpty()
        ui.board.visibility = if (showBoard) View.VISIBLE else View.GONE
        if (showBoard) ui.board.show(room)
        val choice = room.offer
        val team = room.leader
        val canVerify = team?.let { it.phase == Phase.ASSIGNED && it.done == it.cameras.toSet() } == true
        ui.setCrew(room.camera, room.size, room.connected)
        ui.subject.isEnabled = host && !busy && !camera.isRecording && team?.phase !in setOf(Phase.OBSERVE,Phase.ASSIGNED,Phase.RECHECK)
        if (!host && room.subject.isNotBlank() && ui.subject.text.toString() != room.subject) ui.subject.setText(room.subject)
        ui.route.text = route.title
        ui.route.isEnabled = !busy; ui.sample.isEnabled = !busy && !camera.isRecording
        ui.team.isEnabled = !busy && !camera.isRecording
        ui.status.text = when {
            busy -> "Framing check"
            room.lastVerdict == true -> "Fresh views verified"
            room.lastVerdict == false -> "Crew needs another check"
            room.needsFrame -> if (room.freshRequest) "Fresh view requested" else "Framing check requested"
            choice != null && !room.done -> when (choice.adjustment) {
                "WIDEN_CURRENT" -> "Widen your shot"
                "TIGHTEN_CURRENT" -> "Tighten your shot"
                else -> "Hold your shot"
            }
            room.done -> "Ready for fresh check"
            room.size > 1 && !room.connected -> "Connecting the crew"
            room.size > 1 -> "Crew connected"
            else -> "Live camera"
        }
        ui.message.text = when {
            !cameraAllowed -> "Enable the camera for a live check, or try a practice scene."
            busy -> "Checking a fresh camera frame…"
            choice != null && !room.done -> when (choice.adjustment) {
                "TIGHTEN_CURRENT" -> "Move closer or zoom in."
                "WIDEN_CURRENT" -> "Step back if clear, or zoom out."
                else -> "Keep the camera where it is."
            }
            room.size == 1 && room.round.isBlank() -> if (name.isBlank()) "Set your subject in Direction sheet."
                else "Subject: $name"
            else -> room.note
        }
        ui.setCueReason(if (choice != null && !room.done && !busy) {
            val framing = choice.framing.lowercase()
            val role = if (choice.backup) "Your camera covers the backup $framing view."
                else "Your camera covers the $framing view."
            role + if (room.accepted) " Mark ready when the shot is set." else ""
        } else "")
        ui.receipt.text = receipt
        ui.receipt.visibility = if (receipt.isBlank()) View.GONE else View.VISIBLE
        ui.totals.text = listOfNotNull(
            team?.takeIf { it.phase == Phase.ASSIGNED }?.let { "Ready " + it.done.size + "/" + room.size },
            room.originals.takeIf { it.isNotEmpty() }?.let { "Original saved · " + it.sorted().joinToString(", ") },
            savedFile.takeIf { it.isNotBlank() && room.size == 1 }?.let { "Last take · " + it }
        ).joinToString("    ")
        ui.totals.visibility = if (ui.totals.text.isBlank()) View.GONE else View.VISIBLE
        ui.check.text = when {
            busy -> checkingLabel()
            room.needsFrame -> "I see the subject · Check frame"
            choice != null && !room.accepted -> "Accept cue"
            room.accepted && !room.done -> "My shot is ready"
            canVerify -> "Verify fresh views"
            !host -> "Waiting for lead camera"
            room.size > 1 && !room.connected -> "Check camera A"
            team?.phase in setOf(Phase.OBSERVE, Phase.RECHECK, Phase.ASSIGNED) -> "Waiting for crew"
            room.size == 1 -> "Check my frame"
            else -> "Check team framing"
        }
        ui.check.isEnabled = !busy && !needsNewReference && (host || room.connected) &&
            (room.needsFrame || choice != null && !room.done || canVerify ||
                host && team?.phase !in setOf(Phase.OBSERVE, Phase.RECHECK, Phase.ASSIGNED) && !camera.isRecording)
        val activeRound = team?.phase in setOf(Phase.OBSERVE, Phase.ASSIGNED, Phase.RECHECK)
        ui.decline.visibility = if (!busy && (choice != null && !room.done || activeRound)) View.VISIBLE else View.GONE
        ui.decline.text = if (choice != null && !room.accepted) "Decline" else "Cancel team check"
        ui.play.visibility = if (lastOriginal != null) View.VISIBLE else View.GONE
        ui.play.isEnabled = !camera.isRecording
        ui.setRecording(camera.isRecording)
    }

    private fun chooseRoute() {
        AlertDialog.Builder(this).setTitle("Where can this frame be analyzed?")
            .setMessage("With cloud fallback, Google may process this phone’s reduced full frame, subject text and matched point if you selected a detail. Use staged scenes for cloud checks. Nearby photo sharing has its own setting.")
            .setPositiveButton("On this phone") { _, _ -> route = Route.PRIVATE; render() }
            .setNeutralButton("Allow cloud fallback") { _, _ -> route = Route.HYBRID; render() }
            .setNegativeButton("Cancel", null).show()
    }
    private fun chooseCrew() {
        CrewSetupDialog(this, room.size, room.camera) { count, name ->
            if (count == 1) room.configure(1, "A") else connect(count, name)
        }.show()
    }
    private fun connect(count: Int, name: String) {
        val missing = nearbyPermissions().filterNot(::granted)
        if (missing.isEmpty()) room.configure(count, name)
        else { pendingCrew = count to name; permissions.launch(missing.toTypedArray()) }
    }
    private fun nearbyPermissions() = buildList {
        if (Build.VERSION.SDK_INT <= 32) { add(Manifest.permission.ACCESS_FINE_LOCATION); add(Manifest.permission.ACCESS_COARSE_LOCATION) }
        if (Build.VERSION.SDK_INT >= 31) { add(Manifest.permission.BLUETOOTH_SCAN); add(Manifest.permission.BLUETOOTH_CONNECT); add(Manifest.permission.BLUETOOTH_ADVERTISE) }
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.NEARBY_WIFI_DEVICES)
    }
    private fun granted(permission: String) = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    private fun invalidateViewport() {
        val hadSelection = selection != null || picker != null || needsNewReference
        resetSelection()
        needsNewReference = hadSelection
        if (work?.isActive == true) {
            work?.cancel()
            work = null
            room.failure("Camera view changed during the check. Check the new view again.")
        }
        render()
    }
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!::ui.isInitialized) return
        ui.root.requestLayout()
        camera.updateViewport()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        if (::ui.isInitialized) outState.putBoolean("direction_sheet", ui.sheetOpen)
        super.onSaveInstanceState(outState)
    }
    override fun onStart() {
        super.onStart()
        if (::camera.isInitialized) camera.startTracking()
        render()
    }
    override fun onStop() {
        dismissPicker()
        if (::camera.isInitialized) camera.stopTracking()
        super.onStop()
    }
    override fun onDestroy() { resetSelection(); work?.cancel(); if (::room.isInitialized) room.close(); if (::camera.isInitialized) camera.close(); super.onDestroy() }
}
