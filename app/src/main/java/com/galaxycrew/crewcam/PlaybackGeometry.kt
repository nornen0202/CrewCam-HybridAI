package com.galaxycrew.crewcam

internal data class PlaybackBox(val x: Float, val y: Float, val width: Float, val height: Float)

internal fun fitPlaybackViews(
    width: Int,
    height: Int,
    gap: Float,
    crops: List<Pair<Int, Int>>,
    adjacent: Boolean,
): List<PlaybackBox> {
    val cellWidth = (width - gap * (crops.size - 1)) / crops.size
    val sizes = crops.map { (w, h) ->
        val scale = minOf(cellWidth / w, height.toFloat() / h)
        w * scale to h * scale
    }
    var groupLeft = (width - sizes.sumOf { it.first.toDouble() }.toFloat() - gap * (sizes.size - 1)) / 2
    return sizes.mapIndexed { index, (w, h) ->
        val x = if (adjacent) groupLeft else index * (cellWidth + gap) + (cellWidth - w) / 2
        groupLeft += w + gap
        PlaybackBox(x, (height - h) / 2, w, h)
    }
}
