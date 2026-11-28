package com.galaxycrew.crewcam

import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.text.InputFilter
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.camera.view.PreviewView

/** Camera and fixed action dock remain available while the subject and crew views scroll. */
internal class CaptureScreen(private val context: Context) {
    private val style = CaptureStyle(context)
    private fun dp(value: Int) = style.dp(value)
    val root = column().apply { setBackgroundColor(style.ink); isFocusableInTouchMode = true }
    val preview = PreviewView(context)
    val team = style.button("Crew setup")
    val settings = style.button("Settings").apply { contentDescription = "Camera settings" }
    val rehearsal = style.button("Try the rehearsal")
    val sample = style.button("Sample checks")
    val enableCamera = style.button("Enable camera", primary = true)
    val route = style.button("On this phone")
    val zoomOut = zoomButton("−", "Zoom out")
    val zoomIn = zoomButton("+", "Zoom in")
    val check = style.button("Check my frame", primary = true)
    val pick = style.button("Select in photo")
    val clear = style.button("Clear selection")
    val share = style.button("Crew photos")
    val details = style.button("Check details")
    val stepBack = CheckBox(context).apply {
        text = "I have space to step back"
        textSize = 15f
        setTextColor(style.text)
        minHeight = dp(48)
    }
    val board = CameraBoard(context)
    val reference = style.label("", 14, style.accent)
    val decline = style.button("Decline")
    private val recordGlyph = ShutterGlyph(style.red)
    val record = ImageButton(context).apply {
        setImageDrawable(recordGlyph)
        setPadding(dp(10), dp(8), dp(10), dp(8))
    }
    val play = style.button("Play last original")
    val subject = EditText(context).apply {
        setSingleLine()
        hint = "e.g. birthday cake"
        setText("birthday cake")
        textSize = 17f
        setTextColor(style.text)
        setHintTextColor(style.muted)
        setSelectAllOnFocus(true)
        filters = arrayOf(InputFilter.LengthFilter(80))
        imeOptions = EditorInfo.IME_ACTION_DONE
        background = style.shape(style.surface, stroke = style.border)
        setPadding(dp(12), dp(9), dp(12), dp(9))
        minHeight = dp(48)
    }
    val frameLabel = style.label("Solo camera", 13, weight = "sans-serif-medium").apply {
        background = style.shape(0xd3151d20.toInt())
        setPadding(dp(10), dp(6), dp(10), dp(6))
    }
    private val recordingTag = style.label("Recording", 13, style.red, "sans-serif-medium").apply {
        background = style.shape(0xe3151d20.toInt())
        setPadding(dp(10), dp(6), dp(10), dp(6))
        visibility = View.GONE
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    val status = style.label("Live camera", 13, style.accent, "sans-serif-medium")
    val message = style.label("Set your subject, then check the frame.", 16).apply {
        maxLines = 3
        ellipsize = TextUtils.TruncateAt.END
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    val receipt = style.label("", 13, style.muted)
    val totals = style.label("", 13, style.muted)
    private val stage = FrameLayout(context).apply { setBackgroundColor(0xff090c0e.toInt()) }
    private val guide = CaptureGuide(context)
    private val zoom = LinearLayout(context).apply {
        addView(zoomOut, LinearLayout.LayoutParams(dp(48), dp(48)))
        addView(zoomIn, LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginStart = dp(5) })
    }
    private val empty = emptyStage()
    private val rail = column().apply { setBackgroundColor(style.panel) }
    private val options = column()
    private val dock = column().apply { setBackgroundColor(style.ink) }
    private val sheet = settingsSheet()
    private var recording = false
    private var cameraAccess = false

    init {
        subject.setOnEditorActionListener { field, action, event ->
            val enter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP
            if (action == EditorInfo.IME_ACTION_DONE || enter) {
                context.getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(field.windowToken, 0)
                root.requestFocus()
                true
            } else false
        }
        root.addView(header())
        root.addView(CaptureSplit(), LinearLayout.LayoutParams(-1, 0, 1f))
        stage.addView(preview, FrameLayout.LayoutParams(-1, -1))
        stage.addView(guide, FrameLayout.LayoutParams(-1, -1))
        stage.addView(frameLabel, overlay(Gravity.TOP or Gravity.START))
        stage.addView(recordingTag, overlay(Gravity.TOP or Gravity.END))
        stage.addView(zoom, overlay(Gravity.BOTTOM or Gravity.END))
        stage.addView(empty, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))

        val scroll = ScrollView(context).apply { addView(options); clipToPadding = false; setPadding(dp(12), dp(10), dp(12), dp(10)) }
        rail.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val subjectLabel = style.label("Subject in view", 14, style.muted, "sans-serif-medium")
        subject.id = View.generateViewId()
        subjectLabel.labelFor = subject.id
        options.addView(subjectLabel)
        options.addView(subject, spaced(6))
        options.addView(buttonRow(pick, clear), spaced(7))
        options.addView(reference, spaced(5))
        options.addView(receipt, spaced(9))
        options.addView(totals, spaced(4))
        options.addView(board, spaced(10))

        dock.setPadding(dp(12), dp(9), dp(12), dp(10))
        rail.addView(dock)
        dock.addView(status)
        dock.addView(message, spaced(3))
        val actions = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        actions.addView(check, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(record, LinearLayout.LayoutParams(dp(54), dp(50)).apply { marginStart = dp(8) })
        dock.addView(actions, spaced(8))
        dock.addView(decline, spaced(5))
        decline.visibility = View.GONE
        play.visibility = View.GONE
        setCameraAccess(false)
        setRecording(false)
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                val keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom
                view.setPadding(bars.left, bars.top, bars.right, maxOf(keyboard, bars.bottom))
                dock.visibility = if (insets.isVisible(WindowInsets.Type.ime()) && subject.hasFocus()) View.GONE else View.VISIBLE
            }
            insets
        }
    }

    fun setCameraAccess(granted: Boolean) {
        cameraAccess = granted
        empty.visibility = if (granted) View.GONE else View.VISIBLE
        for (view in listOf(guide, frameLabel, zoom, check, record, pick)) {
            view.visibility = if (granted) View.VISIBLE else View.GONE
        }
    }

    fun setRecording(active: Boolean) {
        if (record.contentDescription != null && recording == active) return
        recording = active
        recordGlyph.recording = active
        val action = if (active) "Stop recording" else "Record original"
        record.contentDescription = action
        record.tooltipText = action
        record.background = style.background(if (active) style.red else style.surface, radius = 14)
        recordingTag.visibility = if (cameraAccess && active) View.VISIBLE else View.GONE
    }

    fun showSettings() = sheet.show()
    fun closeSettings() = sheet.dismiss()

    private fun header() = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), dp(4), dp(10), dp(4))
        addView(style.label("CrewCam", 22, weight = "sans-serif-medium"), LinearLayout.LayoutParams(0, -2, 1f))
        addView(team)
        addView(settings, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
    }

    private fun emptyStage() = column().apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        addView(enableCamera, LinearLayout.LayoutParams(dp(174), -2))
        addView(style.button("Try the rehearsal").apply { setOnClickListener { rehearsal.performClick() } }, spaced(7))
        addView(style.button("Sample checks").apply { setOnClickListener { sample.performClick() } }, spaced(7))
    }

    private fun settingsSheet(): AlertDialog {
        val panel = column().apply {
            setPadding(dp(20), dp(6), dp(20), dp(12))
            addView(style.label("Analysis and sharing", 14, style.muted, "sans-serif-medium"))
            for (view in listOf(route, share, stepBack, details, play)) addView(view, spaced(6))
            addView(style.label("Practice and diagnostics", 14, style.muted, "sans-serif-medium"), spaced(10))
            addView(rehearsal, spaced(6))
            addView(sample, spaced(6))
        }
        return AlertDialog.Builder(context).setTitle("Camera settings")
            .setView(ScrollView(context).apply { addView(panel) })
            .setPositiveButton("Close", null).create()
    }

    private fun zoomButton(value: String, description: String) = style.button(value).apply {
        textSize = 24f
        contentDescription = description
        background = style.background(0xd5202b31.toInt())
    }
    private fun column() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    private fun spaced(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }
    private fun overlay(gravity: Int) = FrameLayout.LayoutParams(-2, -2, gravity).apply {
        setMargins(dp(10), dp(10), dp(10), dp(10))
    }
    private fun buttonRow(first: View, second: View) = LinearLayout(context).apply {
        addView(first, LinearLayout.LayoutParams(0, -2, 1f))
        addView(second, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(6) })
    }

    private inner class CaptureSplit : ViewGroup(context) {
        private var layout = CaptureGeometry(false, 0, 0)
        init { addView(stage); addView(rail) }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            val height = MeasureSpec.getSize(heightMeasureSpec)
            val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            layout = CaptureGeometry.fit(width, height, resources.displayMetrics.density, landscape)
            val railWidth = if (layout.horizontal) width - layout.previewWidth else width
            val railHeight = if (layout.horizontal) height else height - layout.previewHeight
            val statusLines = if (railHeight < dp(230)) 2 else 3
            if (message.maxLines != statusLines) message.maxLines = statusLines
            stage.measure(exact(layout.previewWidth), exact(layout.previewHeight))
            rail.measure(exact(railWidth), exact(railHeight))
            setMeasuredDimension(width, height)
        }

        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
            stage.layout(0, 0, layout.previewWidth, layout.previewHeight)
            val x = if (layout.horizontal) layout.previewWidth else 0
            val y = if (layout.horizontal) 0 else layout.previewHeight
            rail.layout(x, y, right - left, bottom - top)
        }

        private fun exact(size: Int) = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)
    }
}

private class CaptureGuide(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x80ffffff.toInt()
        strokeWidth = resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        val inset = minOf(width, height) * .055f
        val arm = inset * .75f
        for (dx in listOf(1, -1)) for (dy in listOf(1, -1)) {
            val x = if (dx > 0) inset else width - inset
            val y = if (dy > 0) inset else height - inset
            canvas.drawLine(x, y, x + dx * arm, y, paint)
            canvas.drawLine(x, y, x, y + dy * arm, paint)
        }
    }
}

private class ShutterGlyph(private val red: Int) : Drawable() {
    var recording = false
        set(value) { field = value; invalidateSelf() }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val x = bounds.exactCenterX()
        val y = bounds.exactCenterY()
        val size = minOf(bounds.width(), bounds.height()) / 2f
        paint.color = if (recording) 0xff192125.toInt() else red
        if (recording) {
            val half = size * .54f
            canvas.drawRoundRect(x - half, y - half, x + half, y + half, half * .18f, half * .18f, paint)
        } else {
            canvas.drawCircle(x, y, size * .72f, paint)
        }
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("See android.graphics.drawable.Drawable.getOpacity")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
