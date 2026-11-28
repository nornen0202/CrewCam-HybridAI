package com.galaxycrew.crewcam

import android.content.Context
import android.os.Build
import android.os.SystemClock
import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile

internal class RunJournal(context: Context) {
    private val output = File(context.filesDir, "runs.jsonl")
    @Synchronized fun append(event: JSONObject) {
        event.put("device", Build.MODEL).put("android", Build.VERSION.RELEASE)
            .put("build", BuildConfig.VERSION_NAME).put("uptime_ms", SystemClock.elapsedRealtime())
            .put("utc_ms", System.currentTimeMillis())
        output.appendText(event.toString() + "\n")
    }

    @Synchronized fun previousSampleFailures(): Map<String, Int> {
        if (!output.isFile) return emptyMap()
        return RandomAccessFile(output, "r").use { file ->
            val length = file.length()
            val start = (length - 256 * 1024).coerceAtLeast(0)
            file.seek(start)
            val tail = ByteArray((length - start).toInt())
            file.readFully(tail)
            val lines = tail.toString(Charsets.UTF_8).lineSequence()
            previousSampleFailures(if (start == 0L) lines else lines.drop(1))
        }
    }

    companion object {
        internal fun previousSampleFailures(lines: Sequence<String>): Map<String, Int> {
            val failures = mutableMapOf<String, Int>()
            for (line in lines) {
                if (!line.contains("\"origin\":\"generated sample\"") || !line.contains("\"build\":\"0.3-hybrid\"")) continue
                val event = try { JSONObject(line) } catch (_: org.json.JSONException) { continue }
                if (event.optString("origin") != "generated sample" || event.optString("build") != "0.3-hybrid" ||
                    event.optString("event") != "inference" || event.optString("round") != "sample" ||
                    event.optString("source") != "ON_DEVICE" || event.optString("result") != "failed" ||
                    event.optString("error_type") != "InvalidLocalReply") continue
                val sample = event.opt("sample_response") as? String ?: continue
                val kind = try {
                    FrameGroundingContract.parse(LocalResponseJson.unwrap(sample))
                    "UNCLASSIFIED"
                } catch (e: LocalOutputFailure) {
                    e.kind
                }
                failures[kind] = failures.getOrDefault(kind, 0) + 1
            }
            return failures.toSortedMap()
        }
    }
}
