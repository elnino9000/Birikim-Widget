package com.birikim.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

/** Durak noktalı ilerleme çubuğu: %25 · %50 · %75 · %100 */
object Bar {
    fun make(percent: Double, w: Int = 1000, h: Int = 96): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val padX = 26f
        val barY = h * 0.30f
        val barH = h * 0.16f
        val left = padX
        val right = w - padX
        val frac = (percent / 100.0).coerceIn(0.0, 1.0).toFloat()
        val done = percent >= 100.0

        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x24FFFFFF }
        cv.drawRoundRect(RectF(left, barY - barH / 2, right, barY + barH / 2), barH / 2, barH / 2, track)

        if (frac > 0f) {
            val fx = left + (right - left) * frac
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(left, 0f, right, 0f,
                    if (done) intArrayOf(0xFFF59E0B.toInt(), 0xFFFACC15.toInt())
                    else intArrayOf(0xFF14B8A6.toInt(), 0xFF22C55E.toInt(), 0xFFFACC15.toInt()),
                    null, Shader.TileMode.CLAMP)
            }
            val glow = Paint(fill).apply { alpha = 70 }
            cv.drawRoundRect(RectF(left, barY - barH, Math.max(fx, left + barH), barY + barH), barH, barH, glow)
            cv.drawRoundRect(RectF(left, barY - barH / 2, Math.max(fx, left + barH), barY + barH / 2), barH / 2, barH / 2, fill)
        }

        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textSize = h * 0.27f
            textAlign = Paint.Align.CENTER
        }
        for (m in intArrayOf(25, 50, 75, 100)) {
            var x = left + (right - left) * (m / 100f)
            val reached = percent >= m
            val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (reached) 0xFFFACC15.toInt() else 0xFF2A3346.toInt()
            }
            val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = if (reached) 0xFFFFF3B0.toInt() else 0x55FFFFFF
            }
            val r = barH * 0.85f
            cv.drawCircle(x, barY, r, dot)
            cv.drawCircle(x, barY, r, ring)
            label.color = if (reached) 0xFFFACC15.toInt() else 0x80FFFFFF.toInt()
            if (m == 100) { label.textAlign = Paint.Align.RIGHT; x = right + 4f }
            cv.drawText("%$m", x, h - 6f, label)
            label.textAlign = Paint.Align.CENTER
        }
        return bmp
    }
}
