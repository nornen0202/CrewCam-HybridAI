package com.galaxycrew.crewcam

import com.google.firebase.ai.annotations.Generable
import com.google.firebase.ai.annotations.Guide
import kotlinx.serialization.Serializable

@Serializable
@Generable(description = "Location of one named subject in the entire photograph")
@Suppress("PropertyName")
data class FramingResponse(
    @Guide(description = "Two to six words of visible evidence")
    val evidence: String,
    @Guide(description = "Whether the named subject is visible")
    val target_visible: Boolean,
    @Guide(description = "Whether the extent of the visible subject can be judged confidently")
    val extent_clear: Boolean,
    @Guide(description = "Top, left, bottom, right on the 0 to 1000 photo grid", minItems = 4, maxItems = 4)
    val box_2d: List<Int>,
    @Guide(description = "Whether the edge of the photo cuts the subject")
    val frame_edge_cut: Boolean,
) {
    companion object
}
