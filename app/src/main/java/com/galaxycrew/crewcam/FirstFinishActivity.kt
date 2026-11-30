package com.galaxycrew.crewcam

import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Authored crops of one generated scene, for a study separate from inference. */
internal object FirstFinishStudy {
    private data class Anchor(val frame: Int, val x: Int, val y: Int)
    private val runner = listOf(
        Anchor(0, 880, 224), Anchor(24, 853, 215), Anchor(48, 821, 205),
        Anchor(72, 804, 195), Anchor(96, 795, 185), Anchor(119, 777, 181),
    )

    val views = listOf(
        PlaybackView("A · Runner") { width, height, position ->
            val frame = (position * .024f).coerceIn(0f, 119f)
            val nextIndex = runner.indexOfFirst { it.frame >= frame }.coerceAtLeast(1)
            val first = runner[nextIndex - 1]
            val next = runner[nextIndex]
            val portion = (frame - first.frame) / (next.frame - first.frame)
            window(width, height, first.x + (next.x - first.x) * portion, first.y + (next.y - first.y) * portion)
        },
        PlaybackView("B · Runner + supporter") { width, height, _ -> fixed(width, height, 60f, 0f, 1060f, 720f) },
    )

    /** A fixed region in 1280x720 source coordinates, scaled to the decoded frame. */
    private fun fixed(width: Int, height: Int, left: Float, top: Float, right: Float, bottom: Float): Rect {
        fun x(value: Float) = (value * width / 1280f).roundToInt()
        fun y(value: Float) = (value * height / 720f).roundToInt()
        return Rect(x(left), y(top), x(right), y(bottom))
    }

    private fun window(width: Int, height: Int, centerX: Float, centerY: Float): Rect {
        return fixed(width, height, centerX - 158f, centerY - 178f, centerX + 158f, centerY + 178f)
    }
}

class FirstFinishActivity : ComponentActivity() {
    private var clip: RehearsalSource? = null
    private var playback: VirtualFramePlayer? = null
    private var stopPlayback: () -> Unit = {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val style = CaptureStyle(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(style.ink)
        }
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(style.dp(14), style.dp(4), style.dp(12), style.dp(4))
            addView(style.label("First Finish", 23, weight = "sans-serif-medium"), LinearLayout.LayoutParams(0, -2, 1f))
            addView(style.button("Close").apply { setOnClickListener { finish() } })
        }
        val surface = FrameLayout(this)
        val loading = style.label("Opening First Finish…", 15, style.muted).apply {
            gravity = Gravity.CENTER
            setPadding(style.dp(12), style.dp(12), style.dp(12), style.dp(12))
        }
        surface.addView(loading, FrameLayout.LayoutParams(-1, -1))
        val clock = style.label("Same source · 0.00 s", 14, style.muted).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        val play = style.button("Play both views", primary = true).apply { isEnabled = false }
        val footer = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(style.dp(14), style.dp(6), style.dp(12), style.dp(8))
            addView(clock, LinearLayout.LayoutParams(0, -2, 1f))
            addView(play, LinearLayout.LayoutParams(-2, -2).apply { marginStart = style.dp(8) })
        }
        root.addView(toolbar)
        root.addView(style.label("1 phone · 2 virtual views · Manually framed from one Google Flow clip", 13, style.muted).apply {
            setPadding(style.dp(14), 0, style.dp(14), style.dp(7))
        })
        root.addView(surface, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(footer)
        if (Build.VERSION.SDK_INT >= 30) root.setOnApplyWindowInsetsListener { v, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setContentView(root)
        var playing = false
        fun idle(action: String) {
            playing = false
            play.text = action
        }
        stopPlayback = {
            if (playing) {
                playback?.stop()
                clock.text = "Same source · 0.00 s"
                idle("Play both views")
            }
        }
        lifecycleScope.launch {
            try {
                val src = withContext(Dispatchers.IO) {
                    RehearsalSource.open(this@FirstFinishActivity, builtIn = RehearsalSource.BuiltIn.FIRST_FINISH)
                }
                if (src == null) {
                    loading.text = "The First Finish clip is missing from this build."
                    return@launch
                }
                clip = src
                val still = withContext(Dispatchers.IO) { src.frame(0L).image }
                val player = VirtualFramePlayer(
                    this@FirstFinishActivity, src.file, FirstFinishStudy.views, maxRasterWidth = 1280, overlayLabels = true,
                )
                playback = player
                surface.removeView(loading)
                surface.addView(player, FrameLayout.LayoutParams(-1, -1))
                player.poster(still)
                player.onTime = { position, duration ->
                    clock.text = time(position, duration)
                }
                player.onEnd = { duration ->
                    clock.text = time(duration, duration)
                    idle("Replay both views")
                }
                player.onError = {
                    clock.text = "Playback stopped."
                    idle("Try playback again")
                }
                play.setOnClickListener {
                    if (playing) {
                        stopPlayback()
                    } else {
                        playing = true
                        play.text = "Stop playback"
                        player.play()
                    }
                }
                play.isEnabled = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                loading.text = "The bundled First Finish clip could not be opened."
            }
        }
    }

    private fun time(position: Int, duration: Int) =
        String.format(Locale.getDefault(), "Same source · %.2f / %.2f s", position / 1000.0, duration / 1000.0)

    override fun onStop() {
        stopPlayback()
        super.onStop()
    }

    override fun onDestroy() {
        playback?.stop()
        clip?.let {
            it.close()
            it.file.delete()
        }
        super.onDestroy()
    }
}
