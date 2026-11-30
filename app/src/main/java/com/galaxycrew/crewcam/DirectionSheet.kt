package com.galaxycrew.crewcam

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.text.InputFilter
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import kotlin.math.abs

internal class DirectionSheet(context: Context, private val style: CaptureStyle) : LinearLayout(context) {
    var close: () -> Unit = {}
    val subject = EditText(context).apply {
        id = View.generateViewId()
        setSingleLine()
        hint = "e.g. birthday cake"
        setText("birthday cake")
        textSize = 17f
        setTextColor(style.text)
        setHintTextColor(style.muted)
        setSelectAllOnFocus(true)
        filters = arrayOf(InputFilter.LengthFilter(80))
        imeOptions = EditorInfo.IME_ACTION_DONE
        background = style.shape(style.plate, 8, style.border)
        setPadding(dp(12), dp(9), dp(12), dp(9))
        minHeight = dp(48)
    }
    val pick = style.button("Select in photo")
    val clear = style.button("Clear selection").apply { visibility = GONE }
    val reference = style.label("", 14, style.accent)
    val receipt = style.label("", 13, style.muted)
    val totals = style.label("", 13, style.muted)
    val board = CameraBoard(context)
    val cueSlot = column()
    val actionSlot = column()
    private val collapse = style.iconButton(R.drawable.finder_collapse_direction_sheet, "Collapse direction sheet")
    private val grip = object : LinearLayout(context) {
        private var initialX = 0f
        private var initialY = 0f
        private val slop = ViewConfiguration.get(context).scaledTouchSlop

        override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                initialX = event.x
                initialY = event.y
            }
            return event.actionMasked == MotionEvent.ACTION_MOVE && closingSwipe(event, slop.toFloat())
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_UP && closingSwipe(event, dp(30).toFloat())) close()
            return true
        }

        private fun closingSwipe(event: MotionEvent, distance: Float): Boolean {
            val dx = event.x - initialX
            val dy = event.y - initialY
            return if (dockedRight) dx > distance && dx > abs(dy) else dy > distance && dy > abs(dx)
        }
    }.apply { orientation = VERTICAL }
    private val handle = View(context).apply {
        background = style.shape(style.border, 2)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private val scroll = ScrollView(context).apply { isFillViewport = false }
    private var dockedRight = false

    init {
        orientation = VERTICAL
        isFocusableInTouchMode = true
        setPadding(dp(12), 0, dp(12), dp(8))
        grip.addView(handle, LayoutParams(dp(30), dp(4)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(5)
        })
        grip.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(style.label("Direction sheet", 16, weight = "sans-serif-medium").apply {
                if (android.os.Build.VERSION.SDK_INT >= 28) isAccessibilityHeading = true
            }, LayoutParams(0, -2, 1f))
            addView(collapse, LayoutParams(dp(48), dp(48)))
        })
        addView(grip, LayoutParams(-1, -2))
        addView(View(context).apply { setBackgroundColor(style.border) }, LayoutParams(-1, dp(1)))
        collapse.setOnClickListener { close() }
        addView(scroll, LayoutParams(-1, 0, 1f))
        val subjectLabel = style.label("Subject in view", 14, style.muted, "sans-serif-medium").apply {
            labelFor = subject.id
        }
        scroll.addView(column().apply {
            setPadding(0, dp(9), 0, dp(8))
            addView(cueSlot)
            addView(subjectLabel, spaced(14))
            addView(subject, spaced(4))
            addView(LinearLayout(context).apply {
                addView(pick, LayoutParams(0, -2, 1f))
                addView(clear, LayoutParams(0, -2, 1f).apply { marginStart = dp(6) })
            }, spaced(6))
            addView(reference, spaced(5))
            addView(totals, spaced(6))
            addView(receipt, spaced(6))
            addView(board, spaced(10))
        })
        addView(actionSlot, spaced(3))
    }

    fun arrange(horizontal: Boolean, keyboard: Boolean) {
        if (dockedRight != horizontal || background == null) {
            dockedRight = horizontal
            collapse.setImageResource(if (horizontal) R.drawable.finder_collapse_direction_sheet
                else R.drawable.finder_collapse_direction_sheet1)
            handle.visibility = if (horizontal) GONE else VISIBLE
            background = GradientDrawable().apply {
                setColor(style.panel)
                val top = if (horizontal) 0f else dp(14).toFloat()
                cornerRadii = floatArrayOf(top, top, top, top, 0f, 0f, 0f, 0f)
            }
        }
        actionSlot.visibility = if (keyboard) GONE else VISIBLE
    }

    fun start() { scroll.scrollTo(0, 0); requestFocus() }
    private fun column() = LinearLayout(context).apply { orientation = VERTICAL }
    private fun dp(n: Int) = style.dp(n)
    private fun spaced(top: Int) = LayoutParams(-1, -2).apply { topMargin = dp(top) }
}
