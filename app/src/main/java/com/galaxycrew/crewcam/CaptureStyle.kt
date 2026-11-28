package com.galaxycrew.crewcam

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.TextView

internal class CaptureStyle(private val context: Context) {
    val ink = Color.rgb(15, 21, 24)
    val panel = Color.rgb(22, 30, 34)
    val surface = Color.rgb(36, 47, 52)
    val border = Color.rgb(54, 66, 71)
    val text = Color.rgb(244, 248, 247)
    val muted = Color.rgb(175, 191, 194)
    val accent = Color.rgb(167, 242, 204)
    val red = Color.rgb(255, 111, 105)
    val amber = Color.rgb(249, 203, 143)

    fun dp(value: Int) = (value * context.resources.displayMetrics.density + .5f).toInt()

    fun shape(color: Int, radius: Int = 12, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }

    fun background(color: Int, radius: Int = 12, stroke: Int? = null) = RippleDrawable(
        ColorStateList.valueOf(0x30ffffff), shape(color, radius, stroke), null,
    )

    fun label(value: String, size: Int, color: Int = text, weight: String = "sans-serif") = TextView(context).apply {
        this.text = value
        textSize = size.toFloat()
        setTextColor(color)
        typeface = Typeface.create(weight, Typeface.NORMAL)
    }

    fun button(value: String, primary: Boolean = false) = Button(context).apply {
        text = value
        isAllCaps = false
        textSize = 14f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        gravity = Gravity.CENTER
        minWidth = 0
        minimumWidth = 0
        minHeight = dp(48)
        minimumHeight = dp(48)
        setPadding(dp(10), dp(5), dp(10), dp(5))
        stateListAnimator = null
        backgroundTintList = null
        background = StateListDrawable().apply {
            addState(intArrayOf(-android.R.attr.state_enabled), shape(panel, stroke = border))
            addState(intArrayOf(), background(if (primary) accent else surface))
        }
        setTextColor(ColorStateList(
            arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
            intArrayOf(muted, if (primary) ink else this@CaptureStyle.text),
        ))
    }
}
