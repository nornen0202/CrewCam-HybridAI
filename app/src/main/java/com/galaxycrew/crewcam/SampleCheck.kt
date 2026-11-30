package com.galaxycrew.crewcam

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.SystemClock

/** Locally drawn and visibly labelled. This image contains no camera or personal data. */
internal object SampleCheck {
    const val subject = "race bib number 12"
    enum class View(val width: Float, val height: Float, val caption: String) {
        WIDE(190f, 128f, "Generated image · race bib 12, wide"),
        MEDIUM(340f, 230f, "Generated image · race bib 12, medium"),
        CLOSE(560f, 398f, "Generated image · race bib 12, close"),
        EMPTY(0f, 0f, "Generated image · empty track")
    }
    fun frame(view: View = View.WIDE): Frame {
        val image = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        canvas.drawColor(Color.rgb(220, 231, 238))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.rgb(106, 137, 147)
        canvas.drawRect(0f, 328f, 640f, 480f, paint)
        if (view != View.EMPTY) drawBib(canvas, paint, view)
        return Frame(image, SystemClock.elapsedRealtimeNanos(), "generated sample")
    }

    private fun drawBib(canvas: Canvas, paint: Paint, view: View) {
        val center = 320f
        val left = center - view.width / 2
        val right = center + view.width / 2
        val top = 240f - view.height / 2
        val bottom = top + view.height
        val band = top + view.height * .26f
        paint.color = Color.rgb(48, 84, 83)
        canvas.drawRect(left + 5f, top + 5f, right + 5f, bottom + 5f, paint)
        paint.color = Color.rgb(251, 251, 239)
        canvas.drawRect(left, top, right, bottom, paint)
        paint.color = Color.rgb(26, 72, 68)
        canvas.drawRect(left, top, right, band, paint)
        paint.typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = view.height * .14f
        paint.color = Color.WHITE
        canvas.drawText("RACE BIB", center, top + view.height * .18f, paint)
        paint.textSize = view.height * .62f
        paint.color = Color.rgb(15, 37, 36)
        canvas.drawText("12", center, top + view.height * .83f, paint)
    }
}
