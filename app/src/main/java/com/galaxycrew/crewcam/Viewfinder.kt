package com.galaxycrew.crewcam

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.camera.view.PreviewView
import java.text.NumberFormat

internal class Viewfinder(context: Context, private val style: CaptureStyle) : FrameLayout(context) {
    val preview = PreviewView(context)
    val team = style.cameraButton("Solo camera")
    val settings = style.button("Settings").apply { contentDescription = "Camera settings" }
    val direction = style.button("Direction sheet")
    val cueSlot = LinearLayout(context)
    val enableCamera = style.button("Enable camera", primary = true)
    val rehearsal = style.button("Try the rehearsal")
    val sample = style.button("Sample checks")
    val zoomOut = style.iconButton(R.drawable.finder_zoom_out, "Zoom out", plate = false)
    val zoomIn = style.iconButton(R.drawable.finder_zoom_in, "Zoom in", plate = false)
    private val zoomLabel = style.label("—", 13, weight = "sans-serif-medium").apply {
        gravity = Gravity.CENTER
        minWidth = dp(40)
        setPadding(dp(3), 0, dp(3), 0)
        contentDescription = "Zoom unavailable"
    }
    private val connectionDot = style.art(R.drawable.finder_connected)
    private val connectionLabel = style.label("", 13, weight = "sans-serif-medium")
    private val connection = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(8), dp(6), dp(8), dp(6))
        background = style.shape(style.plate, 7, style.border)
        addView(connectionDot, LinearLayout.LayoutParams(dp(7), dp(7)).apply { marginEnd = dp(5) })
        addView(connectionLabel)
        visibility = GONE
    }
    private val readoutRow = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(team)
        addView(View(context), LinearLayout.LayoutParams(0, 0, 1f))
        addView(connection)
        addView(settings, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
    }
    private val readouts = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(readoutRow, LinearLayout.LayoutParams(-1, -2))
    }
    private val zoom = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = style.shape(style.plate, 8)
        addView(zoomOut, LinearLayout.LayoutParams(dp(48), dp(48)))
        addView(zoomLabel)
        addView(zoomIn, LinearLayout.LayoutParams(dp(48), dp(48)))
    }
    private val shutterFace = style.art(R.drawable.finder_record)
    private val recordLabel = style.label("Record", 12, weight = "sans-serif-medium").apply {
        gravity = Gravity.CENTER
        background = style.shape(style.plate, 4)
        setPadding(dp(5), 0, dp(5), 0)
    }
    val record = object : FrameLayout(context) {
        override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
            super.onInitializeAccessibilityNodeInfo(info)
            info.className = Button::class.java.name
        }
    }.apply {
        isClickable = true
        isFocusable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        background = style.focusBackground(0x00000000, 9)
        contentDescription = "Record original"
        tooltipText = contentDescription
        val parts = listOf(
            Triple(style.art(R.drawable.finder_white_shutter_ring), 52, 0),
            Triple(style.art(R.drawable.finder_ring_gap), 48, 2),
            Triple(shutterFace, 38, 7),
        )
        for ((image, size, top) in parts) addView(image, LayoutParams(dp(size), dp(size),
            Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = dp(top) })
        addView(recordLabel, LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))
        recordLabel.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private val recording = style.label("Recording", 13, style.red, "sans-serif-medium").apply {
        background = style.shape(style.plate, 7, style.border)
        setPadding(dp(8), dp(4), dp(8), dp(4))
        visibility = GONE
        accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
    }
    private val controlSpacer = View(context)
    private val cameraControls = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL or Gravity.END
        addView(direction)
        addView(controlSpacer, LinearLayout.LayoutParams(0, 0, 1f))
        addView(zoom, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        addView(record, LinearLayout.LayoutParams(dp(58), dp(72)).apply { marginStart = dp(6) })
    }
    private val lower = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(cueSlot, LinearLayout.LayoutParams(-1, -2))
        addView(cameraControls, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
    }
    private val arrival = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        for (button in listOf(enableCamera, rehearsal, sample)) {
            addView(button, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = dp(6) })
        }
    }
    private val corners = FrameLayout(context).apply {
        val positions = listOf(
            Gravity.TOP or Gravity.START to R.drawable.finder_viewfinder_corner,
            Gravity.TOP or Gravity.END to R.drawable.finder_viewfinder_corner1,
            Gravity.BOTTOM or Gravity.START to R.drawable.finder_viewfinder_corner2,
            Gravity.BOTTOM or Gravity.END to R.drawable.finder_viewfinder_corner3,
        )
        for ((gravity, art) in positions) addView(style.art(art), LayoutParams(dp(22), dp(22), gravity))
    }
    private var granted = false
    private var active = false
    private var showCue = true
    private var sheetVisible = false
    private var keyboard = false
    private var wideLayout: Boolean? = null
    private var stackedReadouts = false

    init {
        setBackgroundColor(style.ink)
        addView(preview, LayoutParams(-1, -1))
        addView(scrim(true), LayoutParams(-1, dp(103), Gravity.TOP))
        addView(scrim(false), LayoutParams(-1, dp(132), Gravity.BOTTOM))
        addView(corners, LayoutParams(-1, -1).apply {
            setMargins(dp(14), dp(67), dp(14), dp(86))
        })
        addView(readouts, edge(Gravity.TOP))
        addView(recording, edge(Gravity.TOP or Gravity.END).apply { width = -2; topMargin = dp(58) })
        addView(lower, edge(Gravity.BOTTOM))
        addView(arrival, LayoutParams(-2, -2, Gravity.CENTER))
        setZoom(null, false, false)
        refresh()
    }

    fun setCrew(label: String, description: String, connected: Boolean?, short: Boolean) {
        team.text = label
        team.contentDescription = description
        connectionLabel.text = when (connected) {
            true -> if (short) "Connected" else "Crew connected"
            false -> "Connecting"
            null -> ""
        }
        connection.contentDescription = when (connected) {
            true -> "Crew connected"
            false -> "Connecting the crew"
            null -> null
        }
        connection.visibility = if (connected != null) VISIBLE else GONE
        if (connected == false) connectionDot.setColorFilter(style.amber) else connectionDot.clearColorFilter()
    }

    fun setZoom(ratio: Float?, canShrink: Boolean, canGrow: Boolean) {
        val number = NumberFormat.getNumberInstance().apply { minimumFractionDigits = 1; maximumFractionDigits = 2 }
        val label = ratio?.let(number::format)
        zoomLabel.text = label?.let { "${it}×" } ?: "—"
        zoomLabel.contentDescription = label?.let { "Zoom $it times" } ?: "Zoom unavailable"
        zoomOut.isEnabled = canShrink
        zoomIn.isEnabled = canGrow
        zoomOut.imageAlpha = if (canShrink) 255 else 112
        zoomIn.imageAlpha = if (canGrow) 255 else 112
    }

    fun setAccess(hasPermission: Boolean) {
        granted = hasPermission
        refresh()
    }

    fun setRecording(recordingNow: Boolean) {
        if (active == recordingNow) return
        active = recordingNow
        record.contentDescription = if (active) "Stop recording" else "Record original"
        record.tooltipText = record.contentDescription
        recordLabel.text = if (active) "Stop" else "Record"
        if (active) {
            shutterFace.setImageDrawable(style.shape(style.red, 4))
            shutterFace.setPadding(dp(8), dp(8), dp(8), dp(8))
        } else {
            shutterFace.setPadding(0, 0, 0, 0)
            shutterFace.setImageResource(R.drawable.finder_record)
        }
        refresh()
    }

    fun arrange(sheet: Boolean, ime: Boolean) {
        sheetVisible = sheet
        keyboard = ime
        showCue = !sheet
        refresh()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val wide = width >= dp(610) && width > height && showCue
        val compactHeight = height < dp(235)
        val stack = connection.visibility == VISIBLE &&
            width < dp((345 * resources.configuration.fontScale.coerceAtLeast(1f)).toInt())
        if (stackedReadouts != stack) {
            stackedReadouts = stack
            if (stack) {
                readoutRow.removeView(connection)
                readouts.addView(connection, LinearLayout.LayoutParams(-2, -2).apply {
                    gravity = Gravity.END
                    topMargin = dp(4)
                })
            } else {
                readouts.removeView(connection)
                readoutRow.addView(connection, 2, LinearLayout.LayoutParams(-2, -2))
            }
            recording.layoutParams = edge(Gravity.TOP or Gravity.END).apply {
                this.width = -2
                topMargin = dp(if (stack) 86 else 58)
            }
        }
        if (wideLayout != wide) {
            wideLayout = wide
            lower.orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            lower.gravity = Gravity.BOTTOM
            // A weighted spacer makes this wrapped row take the full width and squeezes out the cue.
            controlSpacer.visibility = if (wide) GONE else VISIBLE
            cueSlot.layoutParams = if (wide) LinearLayout.LayoutParams(0, -2, 1f)
                else LinearLayout.LayoutParams(-1, -2)
            cameraControls.layoutParams = LinearLayout.LayoutParams(if (wide) -2 else -1, -2)
                .apply { if (wide) marginStart = dp(8) else topMargin = dp(5) }
        }
        corners.visibility = if (granted && !compactHeight) VISIBLE else GONE
        readouts.visibility = if (keyboard && compactHeight) INVISIBLE else VISIBLE
        for (shortcut in listOf(rehearsal, sample)) {
            shortcut.visibility = if (height >= dp(275)) VISIBLE else GONE
        }
        val recordingText = if (compactHeight) "REC" else "Recording"
        if (recording.text != recordingText) recording.text = recordingText
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun refresh() {
        arrival.visibility = if (granted || keyboard) GONE else VISIBLE
        zoom.visibility = if (granted && !keyboard) VISIBLE else GONE
        record.visibility = zoom.visibility
        direction.visibility = if (sheetVisible || keyboard) GONE else VISIBLE
        cueSlot.visibility = if (granted && showCue && !keyboard) VISIBLE else GONE
        lower.visibility = if (keyboard) GONE else VISIBLE
        recording.visibility = if (granted && active && !keyboard) VISIBLE else GONE
    }

    private fun dp(n: Int) = style.dp(n)

    private fun edge(gravity: Int) = LayoutParams(-1, -2, gravity).apply {
        setMargins(dp(12), dp(5), dp(12), dp(8))
    }

    private fun scrim(top: Boolean) = View(context).apply {
        val alpha = 0xba0a140f.toInt()
        val clear = 0x000a140f
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            if (top) intArrayOf(alpha, clear) else intArrayOf(clear, alpha),
        )
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
