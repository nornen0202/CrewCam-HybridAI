package com.galaxycrew.crewcam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoCandidateContractTest {
    @Test fun quotesTheSubjectLabelAndMakesItOptional() {
        val prompt = PhotoCandidateContract.prompt("ball \"blue\"\nby the plate")
        assertTrue(prompt.contains("\"ball \\\"blue\\\"\\nby the plate\""))
        assertTrue(prompt.contains("first if clearly visible"))
    }

    @Test fun mapsWholePhotoCoordinatesInReplyOrder() {
        val reply = """
            { "boxes": [
                [100, 250, 730, 800], [50, 0, 270, 220], [810, 850, 1000, 1000],
                [810, 0, 1000, 150], [250, 850, 700, 1000]
            ] }
        """.trimIndent()
        assertEquals(
            listOf(
                UnitBox(.25f, .1f, .8f, .73f),
                UnitBox(0f, .05f, .22f, .27f),
                UnitBox(.85f, .81f, 1f, 1f),
                UnitBox(0f, .81f, .15f, 1f),
                UnitBox(.85f, .25f, 1f, .7f),
            ),
            PhotoCandidateContract.parse(reply),
        )
    }

    @Test fun acceptsNoCandidate() {
        assertEquals(emptyList<UnitBox>(), PhotoCandidateContract.parse("""{"boxes":[]}"""))
    }

    @Test fun rejectsInvalidListsWithoutUsingPartialResults() {
        val invalid = listOf(
            "",
            """{"boxes":[],"boxes":[[0,0,100,100]]}""",
            """{"boxes":[],"details":true}""",
            """{"boxes":[]} extra text""",
            """{"boxes":[[0,0,100,100],[0,0,100,100]]}""",
            """{"boxes":[[1,0,100,100],[2,0,100,100],[3,0,100,100],[4,0,100,100],[5,0,100,100],[6,0,100,100]]}""",
            """{"boxes":[[0,0,100,100],null]}""",
            """{"boxes":[[0,0,100,100],]}""",
        )
        for (reply in invalid) assertThrows(reply, LocalOutputFailure::class.java) {
            PhotoCandidateContract.parse(reply)
        }
    }

    @Test fun rejectsMalformedOrOutOfBoundsCoordinates() {
        val invalid = listOf(
            "[200,20,100,110]", "[100,100,110,100]", "[0,0,100]", "[0,0,100,100,150]",
            "[-1,0,100,100]", "[0,0,1001,100]", "[0,0,100.0,100]", "[0,0,1e2,100]",
            "[0,0,0100,100]", "[0,0,0x64,100]", "[0;0;100;100]", """[0,0,"100",100]""",
        )
        for (box in invalid) assertThrows(box, LocalOutputFailure::class.java) {
            PhotoCandidateContract.parse("""{"boxes":[[0,0,10,10],$box]}""")
        }
    }
}
