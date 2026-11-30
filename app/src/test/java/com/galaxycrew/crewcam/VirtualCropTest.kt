package com.galaxycrew.crewcam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class VirtualCropTest {
    @Test
    fun virtualZoomCentersTheObservedSubjectInTheNewInput() {
        val subject = UnitBox(.55f, .60f, .65f, .70f)
        val zoomed = VirtualCrop().scaledAround(subject.x, subject.y, 4f)
        val matched = requireNotNull(zoomed.project(subject))
        assertEquals(.25f, zoomed.fraction, .001f)
        assertEquals(.5f, matched.x, .001f)
        assertEquals(.5f, matched.y, .001f)
        assertEquals(.4f, matched.width, .001f)
        assertEquals(.4f, matched.height, .001f)
    }

    @Test
    fun edgeZoomStaysInsideSourceAndRejectsAnOutsideReference() {
        val rightEdge = VirtualCrop().scaledAround(.99f, .5f, 4f)
        assertEquals(1f, rightEdge.x + rightEdge.fraction, .001f)
        assertNull(rightEdge.project(UnitBox(.1f, .4f, .2f, .5f)))
        val full = rightEdge.scaledAround(.5f, .5f, .1f)
        assertEquals(VirtualCrop(), full)
    }

    @Test
    fun closeOnAnUprightRunnerKeepsTheHeadAndLeavesTheSupporterOut() {
        val runner = UnitBox(.63f, .12f, .77f, .86f)
        val crop = requireNotNull(VirtualCrop().closeOnUpright(runner))
        assertEquals(.74f / 1.35f, crop.fraction, .001f)
        val shown = requireNotNull(crop.project(runner))
        assertEquals(.08f, shown.top, .002f)
        assertTrue(shown.bottom - shown.top >= .85f)
        assertEquals(.5f, shown.x, .002f)
        assertNull(crop.project(UnitBox(.06f, .30f, .23f, .80f)))
        assertTrue(crop.x > .23f && crop.x + crop.fraction <= 1.001f)
    }

    @Test
    fun closeOnAnUprightSubjectWorksFromAnAlreadyZoomedCrop() {
        val full = requireNotNull(VirtualCrop().closeOnUpright(UnitBox(.50f, .20f, .56f, .50f)))
        val zoomed = VirtualCrop(.3f, .1f, .5f)
        val inside = requireNotNull(zoomed.project(UnitBox(.50f, .20f, .56f, .50f)))
        val again = requireNotNull(zoomed.closeOnUpright(inside))
        assertEquals(full.x, again.x, .001f)
        assertEquals(full.y, again.y, .001f)
        assertEquals(full.fraction, again.fraction, .001f)
    }

    @Test
    fun closeOnUprightStaysInsideTheSourceAndLeavesWideSubjectsToTheCenteredCrop() {
        val corner = requireNotNull(VirtualCrop().closeOnUpright(UnitBox(.0f, .0f, .2f, .5f)))
        assertEquals(0f, corner.x, .001f)
        assertEquals(0f, corner.y, .001f)
        val bottom = requireNotNull(VirtualCrop().closeOnUpright(UnitBox(.8f, .5f, .98f, 1f)))
        assertTrue(bottom.x + bottom.fraction <= 1.001f && bottom.y + bottom.fraction <= 1.001f)
        assertNull(VirtualCrop().closeOnUpright(UnitBox(.2f, .4f, .8f, .6f)))
    }

    @Test
    fun closeCropHoldsAnUpperBodyDetailButNotOneOnTheLegs() {
        val crop = requireNotNull(VirtualCrop().closeOnUpright(UnitBox(.63f, .12f, .77f, .86f)))
        assertTrue(crop.holds(UnitBox.around(.70f, .35f)))
        assertFalse(crop.holds(UnitBox.around(.70f, .69f)))
        assertFalse(crop.holds(UnitBox(.66f, .74f, .74f, .86f)))
    }

    @Test
    fun closeCropOfTheRunnerMeasuresAsClose() {
        val runner = UnitBox(.63f, .12f, .77f, .86f)
        val seen = requireNotNull(VirtualCrop().closeOnUpright(runner)?.project(runner))
        val box = listOf(seen.top, seen.left, seen.bottom, seen.right).map { (it * 1000).toInt() }
        val measured = FrameGroundingContract.measure(FramingResponse("runner in a race", true, true, box, false))
        assertEquals("CLOSE", measured.framing)
    }

    @Test
    fun raceSceneUsesEarlierFramesThanOtherClips() {
        val race = RehearsalSource.BuiltIn.FIRST_FINISH.digest
        assertEquals(250_000L, RehearsalSource.initialUsFor(race))
        assertEquals(750_000L, RehearsalSource.freshUsFor(race))
        assertEquals(500_000L, RehearsalSource.initialUsFor(RehearsalSource.FLOW_SHA))
        assertEquals(1_500_000L, RehearsalSource.freshUsFor(RehearsalSource.FLOW_SHA))
    }
}
