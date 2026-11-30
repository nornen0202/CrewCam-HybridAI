package com.galaxycrew.crewcam

import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.core.content.ContextCompat

internal class CaptureScreen(private val context: Context) {
    private val style = CaptureStyle(context)
    private val finder = Viewfinder(context, style)
    private val sheet = DirectionSheet(context, style)
    private val cue = CaptureCue(context, style)
    val root: ViewGroup = CaptureLayout().apply {
        setBackgroundColor(style.ink)
        isFocusableInTouchMode = true
    }
    val preview = finder.preview
    val team = finder.team
    val settings = finder.settings
    val rehearsal = finder.rehearsal
    val sample = finder.sample
    val enableCamera = finder.enableCamera
    val zoomOut = finder.zoomOut
    val zoomIn = finder.zoomIn
    val record = finder.record
    val check = cue.check
    val decline = cue.decline
    val status = cue.status
    val message = cue.message
    val subject = sheet.subject
    val pick = sheet.pick
    val clear = sheet.clear
    val reference = sheet.reference
    val receipt = sheet.receipt
    val totals = sheet.totals
    val board = sheet.board
    val route = style.button("On this phone")
    val firstFinish = style.button("First Finish framing study")
    val share = style.button("Crew photos")
    val details = style.button("Check details")
    val play = style.button("Play last original").apply { visibility = View.GONE }
    val stepBack = CheckBox(context).apply {
        text = "I have space to step back"
        textSize = 15f
        setTextColor(style.text)
        minHeight = style.dp(48)
    }
    private val settingsDialog = settingsSheet()
    private var expanded = false
    val sheetOpen get() = expanded
    private var keyboard = false
    var onSheetChanged: (Boolean) -> Unit = {}
    var captureWidth = 0
        private set
    var captureHeight = 0
        private set

    init {
        root.addView(finder)
        root.addView(sheet)
        sheet.visibility = View.GONE
        cue.mount(finder.cueSlot, sheet, expanded)
        finder.direction.setOnClickListener { setSheetOpen(true) }
        sheet.close = { setSheetOpen(false) }
        subject.setOnEditorActionListener { _, action, event ->
            val enter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP
            if (action == EditorInfo.IME_ACTION_DONE || enter) {
                finishEditing()
                true
            } else false
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                val ime = insets.getInsets(WindowInsets.Type.ime()).bottom
                keyboard = insets.isVisible(WindowInsets.Type.ime())
                view.setPadding(bars.left, bars.top, bars.right, maxOf(ime, bars.bottom))
                view.requestLayout()
            }
            insets
        }
    }

    fun setSheetOpen(open: Boolean) {
        if (expanded == open) return
        if (!open) finishEditing()
        expanded = open
        sheet.visibility = if (open) View.VISIBLE else View.GONE
        cue.mount(finder.cueSlot, sheet, expanded)
        if (open) sheet.start() else finder.direction.post { finder.direction.requestFocus() }
        onSheetChanged(open)
        root.requestLayout()
    }

    fun finishEditing() {
        if (!subject.hasFocus()) return
        ContextCompat.getSystemService(context, InputMethodManager::class.java)
            ?.hideSoftInputFromWindow(subject.windowToken, 0)
        root.requestFocus()
    }

    fun showSubjectError(value: String) {
        setSheetOpen(true)
        subject.error = value
        subject.requestFocus()
        subject.post {
            ContextCompat.getSystemService(context, InputMethodManager::class.java)
                ?.showSoftInput(subject, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    fun setCameraAccess(granted: Boolean) {
        finder.setAccess(granted)
        pick.visibility = if (granted) View.VISIBLE else View.GONE
        check.visibility = if (granted) View.VISIBLE else View.GONE
    }

    fun setCrew(camera: String, size: Int, connected: Boolean) {
        val label = when {
            size == 1 -> "Solo camera"
            camera == "A" -> "Camera A  |  Lead"
            else -> "Camera $camera  |  Join"
        }
        val action = "$label · Crew setup"
        finder.setCrew(label, action, connected.takeIf { size > 1 },
            short = context.resources.configuration.screenWidthDp < 375)
    }

    fun setCueReason(value: String) {
        cue.reason.text = value
        cue.reason.visibility = if (expanded && value.isNotBlank()) View.VISIBLE else View.GONE
    }

    fun setRecording(active: Boolean) = finder.setRecording(active)
    fun setZoom(ratio: Float?, canShrink: Boolean, canGrow: Boolean) = finder.setZoom(ratio, canShrink, canGrow)
    fun showSettings() = settingsDialog.show()
    fun closeSettings() = settingsDialog.dismiss()

    private fun settingsSheet(): AlertDialog {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(style.dp(20), style.dp(6), style.dp(20), style.dp(12))
            fun add(control: View) = addView(control, LinearLayout.LayoutParams(-1, -2).apply { topMargin = style.dp(6) })
            add(firstFinish)
            add(style.label("Analysis and sharing", 14, style.muted, "sans-serif-medium"))
            for (view in listOf(route, share, stepBack, details, play)) add(view)
            add(style.label("Practice and diagnostics", 14, style.muted, "sans-serif-medium"))
            add(style.button("Try the rehearsal").apply { setOnClickListener { rehearsal.performClick() } })
            add(style.button("Sample checks").apply { setOnClickListener { sample.performClick() } })
        }
        return AlertDialog.Builder(context).setTitle("Camera settings")
            .setView(ScrollView(context).apply { addView(panel) })
            .setPositiveButton("Close", null).create()
    }

    private inner class CaptureLayout : ViewGroup(context) {
        private var geometry = CaptureGeometry(false, 0, 0)

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val totalWidth = MeasureSpec.getSize(widthMeasureSpec)
            val totalHeight = MeasureSpec.getSize(heightMeasureSpec)
            val width = (totalWidth - paddingLeft - paddingRight).coerceAtLeast(0)
            val height = (totalHeight - paddingTop - paddingBottom).coerceAtLeast(0)
            val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (!keyboard || captureWidth == 0) {
                // Keep the checked camera crop stable as chrome and keyboard change size.
                captureWidth = width
                captureHeight = height
            }
            geometry = CaptureGeometry.fit(width, height, resources.displayMetrics.density, landscape, expanded)
            val railWidth = if (geometry.horizontal) width - geometry.previewWidth else width
            val railHeight = if (geometry.horizontal) height else height - geometry.previewHeight
            finder.arrange(expanded, keyboard)
            cue.setLayout(expanded, landscape && width > height, width, height, keyboard)
            finder.measure(exact(geometry.previewWidth), exact(geometry.previewHeight))
            if (expanded) {
                sheet.arrange(geometry.horizontal, keyboard)
                sheet.measure(exact(railWidth), exact(railHeight))
            }
            setMeasuredDimension(totalWidth, totalHeight)
        }

        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
            val x = paddingLeft
            val y = paddingTop
            val endX = x + geometry.previewWidth
            val endY = y + geometry.previewHeight
            finder.layout(x, y, endX, endY)
            if (expanded) sheet.layout(
                if (geometry.horizontal) endX else x,
                if (geometry.horizontal) y else endY,
                width - paddingRight,
                height - paddingBottom,
            )
        }

        private fun exact(size: Int) = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)
    }
}
