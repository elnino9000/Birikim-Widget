package com.birikim.widget

import android.content.Context
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar

/** Widget'ın altındaki ilerleme notu */
data class Quote(val text: String, val source: String)

object Quotes {

    /** O günün notu; dokununca sıradakine geçer */
    fun today(c: Context): Quote {
        val list = stats(c)
        val idx = (LocalDate.now().toEpochDay() + Store.quoteShift(c)).toInt()
        return list[Math.floorMod(idx, list.size)]
    }

    private fun stage(p: Double): String = when {
        p >= 100 -> "Hedef tamamlandı! Birikimin hedefi geçti."
        p >= 90 -> "Bitiş çizgisi göründü: hedefin onda dokuzunu geçtin."
        p >= 75 -> "Son çeyrektesin: hedefin dörtte üçünü geçtin."
        p >= 66.67 -> "Hedefin üçte ikisini geçtin."
        p >= 50 -> "Yarı yolu geçtin: hedefin yarısından fazlası kasada."
        p >= 33.34 -> "Hedefin üçte birini geçtin."
        p >= 25 -> "Hedefin dörtte birini geçtin."
        p >= 10 -> "Hedefin onda birini geçtin."
        p > 0 -> "İlk adım atıldı: sıradaki durak %10."
        else -> "Henüz başlangıçtasın: ilk eklemeyle halka dolmaya başlar."
    }

    /** Sadece girilen rakamlardan hesaplanan, yüzdeyle ilgili notlar */
    fun stats(c: Context): List<Quote> {
        val target = Store.target(c)
        val saved = Store.saved(c)
        val out = ArrayList<Quote>()
        if (target <= 0L) {
            out.add(Quote("Hedef tutarını girmek için halkaya dokun.", ""))
            return out
        }
        val p = Store.percent(c)
        val left = target - saved

        out.add(Quote("${Store.pct(p)} tamamlandı · ${stage(p)}", ""))
        if (left <= 0) return out

        val leftPct = 100.0 - p
        out.add(Quote("Kalan ${Store.pct(leftPct)} · ${Store.money(left)}", ""))

        val marks = intArrayOf(10, 25, 50, 75, 90, 100)
        val next = marks.firstOrNull { it > p }
        if (next != null) {
            val need = Math.ceil(target * next / 100.0).toLong() - saved
            if (need > 0) out.add(Quote("%$next durağına ${Store.money(need)} kaldı.", ""))
        }

        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        val moves = Store.history(c).filter { it.kind != 'D' }
        val net30 = moves.filter { it.time >= now - 30 * day }.sumOf { it.delta }
        if (net30 != 0L) {
            val g = net30 * 100.0 / target
            val sign = if (g >= 0) "+" else "−"
            out.add(Quote("Son 30 günde $sign${Store.pct(Math.abs(g))} " +
                (if (g >= 0) "ilerledin." else "geriledin."), ""))
        }

        // Hız tahmini: en az 30 günlük ekle/çıkar geçmişi varsa
        if (moves.isNotEmpty()) {
            val span = now - moves.first().time
            val net = moves.sumOf { it.delta }
            if (span >= 30 * day && net > 0) {
                val perMonth = net.toDouble() / (span.toDouble() / (30.44 * day))
                val pctMonth = perMonth * 100.0 / target
                val months = Math.ceil(left / perMonth).toInt()
                if (months in 1..600) {
                    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, months) }
                    val whenTxt = SimpleDateFormat("MMMM yyyy", Store.TR).format(cal.time)
                    out.add(Quote("Ayda ortalama ${Store.pct(pctMonth)} ilerliyorsun · bu hızla %100: $whenTxt", ""))
                }
            }
        }

        val perDay = Math.ceil(left / 365.0).toLong()
        out.add(Quote("Kalan ${Store.pct(leftPct)} için 1 yılda günde ${Store.money(perDay)} yeter.", ""))
        return out
    }
}
