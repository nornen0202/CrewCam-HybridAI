package com.galaxycrew.crewcam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackGeometryTest {
    @Test fun coverageViewsFitIndependentlyEvenWhenTheCropsHaveDifferentSizes() {
        val views = fitPlaybackViews(640, 200, 6f, listOf(640 to 360, 320 to 180), adjacent = false)
        assertEquals(views[0].width, views[1].width, .001f)
        assertEquals(views[0].height, views[1].height, .001f)
        assertEquals(0f, views[0].x, .001f)
        assertEquals(323f, views[1].x, .001f)
    }

    @Test fun pairedEditorialViewsKeepTheirOrderAndAHairlineGapAtBothSizes() {
        for ((width, height) in listOf(386 to 500, 980 to 320)) {
            val (left, right) = fitPlaybackViews(width, height, 6f, List(2) { 316 to 356 }, adjacent = true)
            assertEquals(left.width, right.width, .001f)
            assertEquals(left.height, right.height, .001f)
            assertEquals(left.x + left.width + 6f, right.x, .001f)
            assertEquals(left.x, width - right.x - right.width, .001f)
            assertTrue(left.height <= height && left.width >= 156f)
        }
    }

    @Test fun runnerAndSupporterCropsStayInsideBothScreensWithoutOverlap() {
        // Runner crop is 316x356 and the fixed supporter crop is 1000x720 in the 1280x720 source.
        for ((width, height) in listOf(386 to 500, 980 to 320)) {
            val (left, right) = fitPlaybackViews(width, height, 6f, listOf(316 to 356, 1000 to 720), adjacent = true)
            for (box in listOf(left, right)) {
                assertTrue(box.x >= -.001f && box.x + box.width <= width + .001f)
                assertTrue(box.y >= -.001f && box.y + box.height <= height + .001f)
                assertTrue(box.width > 0f && box.height > 0f)
            }
            assertTrue(left.x + left.width <= right.x + .001f)
            assertEquals(left.x + left.width + 6f, right.x, .001f)
        }
    }
}
