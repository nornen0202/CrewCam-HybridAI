package com.galaxycrew.crewcam

import android.content.Context
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout

internal class CaptureCue(context: Context, private val style: CaptureStyle) {
    val status = style.label("Live camera", 19, weight = "sans-serif-medium")
    val message = style.label("Set your subject, then check the frame.", 14, style.muted).apply {
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    val check = style.button("Check my frame", primary = true)
    val decline = style.button("Decline").apply { visibility = View.GONE }
    val reason = style.label("", 14, style.muted).apply { visibility = View.GONE }
    private val icon = style.art(R.drawable.finder_framing_cue).apply {
        background = style.shape(style.ink, 8, style.border)
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }
    private val copy = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(status)
        addView(message, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
    }
    private val headline = LinearLayout(context).apply {
        addView(icon, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(8) })
        addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    }
    private val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(headline)
        addView(reason, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }
    private val actions = LinearLayout(context).apply {
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
        addView(decline, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        addView(check, LinearLayout.LayoutParams(-2, -2))
    }
    private val card = LinearLayout(context).apply {
        setPadding(dp(10), dp(9), dp(10), dp(9))
        background = style.shape(style.ink, 13, style.border)
    }
    private data class Presentation(
        val expanded: Boolean,
        val wideEdge: Boolean,
        val roomySheet: Boolean,
        val weightedActions: Boolean,
        val iconVisible: Boolean,
    )
    private var presentation: Presentation? = null

    fun mount(edge: LinearLayout, sheet: DirectionSheet, expanded: Boolean) {
        presentation = null
        detach(content)
        detach(actions)
        detach(card)
        if (expanded) {
            sheet.cueSlot.addView(content)
            sheet.actionSlot.addView(actions)
        } else {
            edge.addView(card, LinearLayout.LayoutParams(-1, -2))
            card.addView(content)
            card.addView(actions)
        }
    }

    fun setLayout(expanded: Boolean, horizontal: Boolean, width: Int, height: Int, keyboard: Boolean) {
        val wideEdge = !expanded && horizontal && width >= dp(725)
        val roomySheet = expanded && horizontal && height >= dp(320)
        val weightedActions = expanded || !wideEdge && width < dp(360)
        val iconVisible = !keyboard && (expanded || height >= dp(255))
        val next = Presentation(expanded, wideEdge, roomySheet, weightedActions, iconVisible)
        if (presentation == next) return
        presentation = next
        card.orientation = if (wideEdge) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        content.layoutParams = if (wideEdge) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2)
        actions.layoutParams = LinearLayout.LayoutParams(if (wideEdge) -2 else -1, -2).apply {
            if (wideEdge) marginStart = dp(8) else topMargin = dp(4)
        }
        val actionWidth = if (weightedActions) 0 else -2
        check.layoutParams = LinearLayout.LayoutParams(actionWidth, -2, if (weightedActions) 1.3f else 0f)
        decline.layoutParams = LinearLayout.LayoutParams(actionWidth, -2, if (weightedActions) 1f else 0f)
            .apply { marginEnd = dp(6) }
        headline.orientation = if (roomySheet) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        copy.layoutParams = if (roomySheet) LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) }
            else LinearLayout.LayoutParams(0, -2, 1f)
        icon.visibility = if (iconVisible) View.VISIBLE else View.GONE
        status.textSize = if (expanded) (if (roomySheet) 27f else 23f) else 19f
        message.maxLines = if (expanded) Int.MAX_VALUE else 2
        message.ellipsize = if (expanded) null else TextUtils.TruncateAt.END
        reason.visibility = if (expanded && reason.text.isNotBlank()) View.VISIBLE else View.GONE
    }

    private fun detach(view: View) = (view.parent as? ViewGroup)?.removeView(view)
    private fun dp(n: Int) = style.dp(n)
}
