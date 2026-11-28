package com.galaxycrew.crewcam

import kotlin.math.roundToInt

internal data class CaptureGeometry(val horizontal: Boolean, val previewWidth: Int, val previewHeight: Int) {
    companion object {
        fun fit(width: Int, height: Int, density: Float, landscape: Boolean): CaptureGeometry {
            fun dp(value: Int) = (value * density).roundToInt()
            if (landscape && width >= dp(420) && width > height) {
                val rail = (width * .36f).roundToInt().coerceIn(dp(206), minOf(dp(342), width - dp(170)))
                return CaptureGeometry(true, width - rail, height)
            }
            val roomForControls = height - dp(224)
            val ideal = minOf((height * .58f).roundToInt(), roomForControls)
            val minimum = minOf(dp(92), height / 3)
            return CaptureGeometry(false, width, ideal.coerceAtLeast(minimum))
        }
    }
}
