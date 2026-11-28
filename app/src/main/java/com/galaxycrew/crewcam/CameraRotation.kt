package com.galaxycrew.crewcam

import android.view.Surface

internal object CameraRotation {
    /** Sensor orientation runs clockwise while the display rotation uses the opposite convention. */
    fun fromGravity(degrees: Int): Int? = when (degrees) {
        in 0..44, in 315..359 -> Surface.ROTATION_0
        in 45..134 -> Surface.ROTATION_270
        in 135..224 -> Surface.ROTATION_180
        in 225..314 -> Surface.ROTATION_90
        else -> null
    }

    fun recordingTarget(display: Int, gravity: Int?) = gravity ?: display
}
