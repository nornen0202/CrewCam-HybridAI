package com.galaxycrew.crewcam

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Rect
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

internal data class PlaybackView(val label: String, val crop: (Int, Int, Int) -> Rect)

internal fun playVirtualPair(
    activity: Activity,
    source: RehearsalSource,
    crops: Map<String, VirtualCrop>,
    finished: (Int, Int, Int) -> Unit,
) {
    val views = listOf("A", "B").map { id ->
        val crop = crops.getValue(id)
        PlaybackView("Virtual $id · " + String.format(Locale.US, "%.2f×", 1 / crop.fraction)) { w, h, _ ->
            crop.pixelRect(w, h)
        }
    }
    val group = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    val labels = LinearLayout(activity)
    for (view in views) {
        val text = TextView(activity).apply {
            this.text = view.label
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
        }
        labels.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
    }
    group.addView(labels)
    val player = VirtualFramePlayer(activity, source.file, views, maxRasterWidth = 640)
    val density = activity.resources.displayMetrics.density
    group.addView(player, LinearLayout.LayoutParams(-1, (160 * density).toInt()))
    val clock = TextView(activity).apply {
        text = "Starting shared source clock…"
        gravity = Gravity.CENTER
        textSize = 15f
    }
    group.addView(clock)
    player.onTime = { position, duration ->
        clock.text = String.format(Locale.US, "Same source · %.2f / %.2f s", position / 1000.0, duration / 1000.0)
    }
    player.onEnd = { duration ->
        clock.text = String.format(Locale.US, "End of source · %.2f s", duration / 1000.0)
    }
    player.onError = { clock.text = "The clip could not play." }
    val dialog = AlertDialog.Builder(activity)
        .setTitle("Virtual A/B playback")
        .setView(group)
        .setPositiveButton("Close", null)
        .create()
    dialog.setOnDismissListener {
        player.stop()
        finished(player.first, player.latest, player.updates)
    }
    dialog.show()
    player.play()
}
