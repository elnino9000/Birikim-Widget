package com.birikim.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface

object Ring {
    fun make(percent: Double, size: Int = 360): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val stroke = size * 0.095f
        val pad = stroke / 2f + size * 0.02f
        val r = RectF(pad, pad, size - pad, size - pad)
        val cx = size / 2f
        val cy = size / 2f
        val done = percent >= 100.0

        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = 0x26FFFFFF
        }
        cv.drawArc(r, 0f, 360f, false, track)

        val frac = (percent / 100.0).coerceIn(0.0, 1.0).toFloat()
        if (frac > 0f) {
            val colors = if (done)
                intArrayOf(0xFFFACC15.toInt(), 0xFFF59E0B.toInt(), 0xFFFDE047.toInt(), 0xFFFACC15.toInt())
            else
                intArrayOf(0xFF14B8A6.toInt(), 0xFF22C55E.toInt(), 0xFFA3E635.toInt(), 0xFFFACC15.toInt(), 0xFF14B8A6.toInt())
            val sweep = SweepGradient(cx, cy, colors, null)
            val m = android.graphics.Matrix()
            m.preRotate(-90f, cx, cy)
            sweep.setLocalMatrix(m)
            val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
                shader = sweep
            }
            // yumuşak parıltı
            val glow = Paint(arc).apply {
                strokeWidth = stroke * 1.5f
                alpha = 60
            }
            val sweepDeg = Math.max(frac * 360f, 2f)
            cv.drawArc(r, -90f, sweepDeg, false, glow)
            cv.drawArc(r, -90f, sweepDeg, false, arc)
        }

        val txt = Store.pct(percent)
        val big = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = size * (if (txt.length <= 3) 0.27f else if (txt.length == 4) 0.23f else 0.19f)
        }
        val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (done) 0xFFFACC15.toInt() else 0xB3FFFFFF.toInt()
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = size * 0.085f
        }
        cv.drawText(txt, cx, cy + big.textSize * 0.30f, big)
        cv.drawText(if (done) "HEDEF TAMAM" else "biriktirildi", cx, cy + big.textSize * 0.30f + small.textSize * 1.45f, small)
        return bmp
    }
}
