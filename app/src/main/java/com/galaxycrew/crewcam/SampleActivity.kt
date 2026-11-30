@file:OptIn(com.google.firebase.ai.type.PublicPreviewAPI::class)

package com.galaxycrew.crewcam

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

class SampleActivity : ComponentActivity() {
    private lateinit var inference: HybridInference
    private lateinit var journal: RunJournal
    private lateinit var screen: SampleScreen
    private var running = false
    private var recentSample: JSONObject? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        journal = RunJournal(this)
        inference = HybridInference { event ->
            journal.append(event)
            if (event.optString("origin") == "generated sample") recentSample = event
        }
        screen = SampleScreen(this, ::runCheck) { finish() }
        setContentView(screen.root)
        screen.showImage(SampleCheck.frame().bitmap, SampleCheck.View.WIDE.caption)
        if (BuildConfig.DEBUG && intent.hasExtra("sample_check")) {
            val index = intent.getIntExtra("sample_check", -1)
            if (index in 0..10) runCheck(index)
        }
    }

    private fun runCheck(index: Int) {
        if (running) return
        running = true
        recentSample = null
        screen.enabled(false)
        screen.status("Checking…")
        lifecycleScope.launch {
            var display = "Check interrupted."
            try {
                display = withTimeout(100_000) {
                    when (index) {
                        0 -> {
                            val readiness = inference.readiness()
                            val previous = withContext(Dispatchers.IO) { journal.previousSampleFailures() }
                            if (previous.isEmpty()) readiness else readiness + "\nRecent 0.3 generated failures\n" +
                                previous.entries.joinToString(" · ") { (kind, count) -> "$kind × $count" }
                        }
                        1 -> { inference.download(screen::status); inference.readiness() }
                        5 -> if (FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotEmpty())
                            "App Check verified for this installation." else "App Check unavailable."
                        7 -> inference.otherCategories()
                        else -> sample(index)
                    }
                }
            } catch (e: TimeoutCancellationException) { display = "The check timed out. Try again." }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                display = listOfNotNull(checkError(e), recentSample?.let(::failureContext)).joinToString("\n")
            }
            finally {
                screen.status(display); screen.enabled(true); running = false
                journal.append(JSONObject().put("event", "sample_status").put("index", index).put("display", display.take(220)))
            }
        }
    }

    private fun failureContext(receipt: JSONObject): String? {
        val source = receipt.opt("source") as? String
        return listOfNotNull(source, outputMode(receipt)).joinToString(" · ").takeIf { it.isNotEmpty() }
    }

    private fun outputMode(receipt: JSONObject): String? =
        (receipt.opt("structured_error_type") as? String)?.let { "text fallback ($it)" }
            ?: receipt.opt("output_mode") as? String

    private suspend fun sample(index: Int): String {
        val view = when (index) { 8 -> SampleCheck.View.MEDIUM; 9 -> SampleCheck.View.CLOSE; 10 -> SampleCheck.View.EMPTY; else -> SampleCheck.View.WIDE }
        val frame = SampleCheck.frame(view)
        val route = when (index) { 2 -> Route.PRIVATE; 4, 6 -> Route.HYBRID; else -> Route.CLOUD }
        screen.showImage(frame.bitmap, if (index == 4) view.caption + " · stable local model requested" else view.caption)
        val result = inference.observe(UUID.randomUUID().toString(), "sample", "A", SampleCheck.subject, frame, route, stableProbe = index == 4)
        val data = result.receipt
        val seconds = String.format(Locale.US, "%.1f s", data.getLong("sdk_ms") / 1000.0)
        val source = if (data.getString("source") == "ON_DEVICE") "ON DEVICE" else "IN CLOUD"
        val model = if (source == "ON DEVICE") data.optString("local_model") else data.optString("response_model")
        val retry = if (data.has("retry_of")) " · format retry" else ""
        val observation = result.grounding.observation.getJSONObject("raw_observation")
        val box = observation.getJSONArray("box_2d")
        val output = outputMode(data).orEmpty()
        return result.grounding.framing + "  ·  " + source + "  ·  " + seconds + "\n" +
            result.grounding.evidence + "\n" + model + retry + " · " + output + "\n" +
            "Box (top, left, bottom, right) / 1000\n" + box +
            " · visible " + observation.getBoolean("target_visible") + " · clear " + observation.getBoolean("extent_clear")
    }
}
