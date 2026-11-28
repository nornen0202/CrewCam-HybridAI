package com.galaxycrew.crewcam

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class RunJournalTest {
    @Test fun countsOnlyPriorOnDeviceGeneratedOutputFailures() {
        val invalid = """{"evidence":"orange ball","target_visible":true,"extent_clear":true,"box_2d":[0,0,0,0],"frame_edge_cut":false}"""
        val reply = "```json\n$invalid\n```"
        fun record() = JSONObject().put("event", "inference").put("origin", "generated sample")
            .put("build", "0.3-hybrid").put("round", "sample").put("source", "ON_DEVICE")
            .put("result", "failed").put("error_type", "InvalidLocalReply").put("sample_response", reply)
        val lines = sequenceOf(
            record(),
            record().put("sample_response", ""),
            record().put("origin", "live camera"),
            record().put("source", "IN_CLOUD"),
            record().put("build", "0.4-hybrid"),
            record().put("result", "valid"),
            record().put("error_type", "FirebaseAIOnDeviceInvalidRequestException"),
        ).map(JSONObject::toString)
        assertEquals(mapOf("BOX_ORDER" to 1, "EMPTY_RESPONSE" to 1), RunJournal.previousSampleFailures(lines))
    }
}
