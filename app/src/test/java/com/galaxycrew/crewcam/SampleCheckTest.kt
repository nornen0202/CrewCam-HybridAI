package com.galaxycrew.crewcam

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleCheckTest {
    @Test fun theNumberedBibCropsLandInDistinctFramingBands() {
        for (view in SampleCheck.View.entries) {
            val visible = view != SampleCheck.View.EMPTY
            val halfWidth = (view.width * 500f / 640f).roundToInt()
            val halfHeight = (view.height * 500f / 480f).roundToInt()
            val box = if (visible) listOf(500 - halfHeight, 500 - halfWidth, 500 + halfHeight, 500 + halfWidth)
                else listOf(0, 0, 0, 0)
            val receipt = FrameGroundingContract.measure(FramingResponse(
                if (visible) SampleCheck.subject else "empty track", visible, visible, box, false,
            ))
            assertEquals(if (visible) view.name else "UNCERTAIN", receipt.framing)
            assertTrue(view.caption.contains(if (visible) "race bib 12" else "empty track"))
        }
    }
}
