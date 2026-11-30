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
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView

internal class CaptureStyle(private val context: Context) {
    val ink = Color.rgb(18, 27, 25)
    val plate = Color.rgb(19, 32, 27)
    val panel = Color.rgb(25, 40, 32)
    val surface = Color.rgb(35, 53, 46)
    val border = Color.rgb(71, 96, 87)
    val text = Color.rgb(240, 244, 237)
    val muted = Color.rgb(186, 203, 194)
    val accent = Color.rgb(188, 234, 207)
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

    fun focusBackground(fill: Int, radius: Int, stroke: Int? = null) = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_focused), background(fill, radius, text))
        addState(intArrayOf(), background(fill, radius, stroke))
    }

    fun art(drawable: Int) = ImageView(context).apply {
        setImageResource(drawable)
        scaleType = ImageView.ScaleType.CENTER
        importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun iconButton(drawable: Int, label: String, plate: Boolean = true) = ImageButton(context).apply {
        setImageResource(drawable)
        scaleType = ImageView.ScaleType.CENTER
        setPadding(0, 0, 0, 0)
        contentDescription = label
        tooltipText = label
        isFocusable = true
        background = focusBackground(if (plate) surface else Color.TRANSPARENT, 8, if (plate) border else null)
    }

    fun cameraButton(value: String) = button(value).apply {
        setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.finder_camera, 0, 0, 0)
        compoundDrawablePadding = dp(6)
        background = focusBackground(plate, 7, border)
    }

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
            addState(intArrayOf(-android.R.attr.state_enabled), shape(panel, 8, border))
            addState(intArrayOf(), focusBackground(if (primary) accent else ink, 8, if (primary) null else border))
        }
        setTextColor(ColorStateList(
            arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
            intArrayOf(muted, if (primary) 0xff102c20.toInt() else this@CaptureStyle.text),
        ))
    }
}
