package com.galaxycrew.crewcam

import android.view.Surface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureGeometryTest {
    @Test fun closedDirectionSheetGivesAllAvailableSpaceToTheViewfinder() {
        assertEquals(CaptureGeometry(false, 386, 688),
            CaptureGeometry.fit(386, 688, 1f, landscape = false, expanded = false))
        assertEquals(CaptureGeometry(false, 980, 450),
            CaptureGeometry.fit(980, 450, 1f, landscape = true, expanded = false))
        assertEquals(CaptureGeometry(true, 640, 450),
            CaptureGeometry.fit(980, 450, 1f, landscape = true, expanded = true))
        assertEquals(CaptureGeometry(false, 386, 421),
            CaptureGeometry.fit(386, 688, 1f, landscape = false, expanded = true))
    }

    @Test fun landscapeGivesThePreviewMostOfTheWidthAndKeepsAUsableRail() {
        for ((width, height) in listOf(624 to 268, 836 to 348, 1190 to 560)) {
            val geometry = CaptureGeometry.fit(width, height, 1f, landscape = true)
            assertTrue(geometry.horizontal)
            assertTrue(geometry.previewWidth > width / 2)
            assertTrue(width - geometry.previewWidth in 206..342)
            assertEquals(height, geometry.previewHeight)
        }
        val narrow = CaptureGeometry.fit(440, 220, 1f, landscape = true)
        assertTrue(narrow.horizontal)
        assertEquals(234, narrow.previewWidth)
    }

    @Test fun portraitPreservesFullPreviewWidthAndLeavesRoomForActions() {
        val portrait = CaptureGeometry.fit(360, 640, 1f, landscape = false)
        assertFalse(portrait.horizontal)
        assertEquals(360, portrait.previewWidth)
        assertTrue(portrait.previewHeight >= 320)
        assertTrue(640 - portrait.previewHeight >= 224)
        val withKeyboard = CaptureGeometry.fit(360, 265, 1f, landscape = false)
        assertFalse(withKeyboard.horizontal)
        assertEquals(360, withKeyboard.previewWidth)
        assertTrue(withKeyboard.previewHeight in 1..110)
        assertTrue(265 - withKeyboard.previewHeight >= 150)
    }

    @Test fun densityAffectsMinimumRailAndZeroSizeRemainsSafe() {
        val highDensity = CaptureGeometry.fit(1800, 660, 3f, landscape = true)
        assertTrue(highDensity.horizontal)
        assertTrue(1800 - highDensity.previewWidth in 618..1026)
        assertEquals(CaptureGeometry(false, 0, 0), CaptureGeometry.fit(0, 0, 3f, landscape = false))
    }

    @Test fun gravityDistinguishesOppositeLandscapeDirectionsAndUnknownFallsBack() {
        assertEquals(Surface.ROTATION_0, CameraRotation.fromGravity(0))
        assertEquals(Surface.ROTATION_270, CameraRotation.fromGravity(90))
        assertEquals(Surface.ROTATION_180, CameraRotation.fromGravity(180))
        assertEquals(Surface.ROTATION_90, CameraRotation.fromGravity(270))
        assertEquals(Surface.ROTATION_0, CameraRotation.fromGravity(359))
        assertNull(CameraRotation.fromGravity(-1))
        assertEquals(Surface.ROTATION_270, CameraRotation.recordingTarget(Surface.ROTATION_90, CameraRotation.fromGravity(90)))
        assertEquals(Surface.ROTATION_90, CameraRotation.recordingTarget(Surface.ROTATION_90, null))
    }
}
