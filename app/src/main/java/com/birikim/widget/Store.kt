package com.birikim.widget

import android.content.Context
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Tek bir işlem: zaman, tutar değişimi (+/-), tür: E=ekle, C=çıkar, D=elle düzeltme */
data class Entry(val time: Long, val delta: Long, val kind: Char)

object Store {
    private const val P = "birikim"
    val TR: Locale = Locale("tr", "TR")

    private fun sp(c: Context) = c.getSharedPreferences(P, Context.MODE_PRIVATE)

    fun name(c: Context): String = sp(c).getString("name", "Birikim Hedefim") ?: "Birikim Hedefim"
    fun target(c: Context): Long = sp(c).getLong("target", 0L)
    fun saved(c: Context): Long = sp(c).getLong("saved", 0L)
    fun quoteShift(c: Context): Int = sp(c).getInt("shift", 0)

    fun percent(c: Context): Double {
        val t = target(c)
        if (t <= 0L) return 0.0
        return saved(c).toDouble() * 100.0 / t.toDouble()
    }

    fun setGoal(c: Context, name: String, target: Long) {
        sp(c).edit().putString("name", name.ifBlank { "Birikim Hedefim" }).putLong("target", target).apply()
    }

    /** Birikimi elle belirli bir tutara ayarla (fark geçmişe "düzeltme" olarak yazılır) */
    fun setSaved(c: Context, value: Long) {
        val v = if (value < 0) 0 else value
        val delta = v - saved(c)
        if (delta == 0L) return
        sp(c).edit().putLong("saved", v).apply()
        log(c, Entry(System.currentTimeMillis(), delta, 'D'))
    }

    /** Para ekle (pozitif) veya çıkar (negatif). Sıfırın altına inmez. Gerçek değişimi döndürür. */
    fun change(c: Context, amount: Long): Long {
        val old = saved(c)
        var nv = old + amount
        if (nv < 0) nv = 0
        val delta = nv - old
        if (delta == 0L) return 0
        sp(c).edit().putLong("saved", nv).apply()
        log(c, Entry(System.currentTimeMillis(), delta, if (delta > 0) 'E' else 'C'))
        return delta
    }

    fun nextQuote(c: Context) {
        sp(c).edit().putInt("shift", quoteShift(c) + 1).apply()
    }

    fun history(c: Context): List<Entry> {
        val raw = sp(c).getString("hist", "") ?: ""
        return raw.lines().mapNotNull { line ->
            val p = line.split("|")
            if (p.size != 3) null else try {
                Entry(p[0].toLong(), p[1].toLong(), p[2].firstOrNull() ?: 'E')
            } catch (e: Exception) { null }
        }
    }

    private fun log(c: Context, e: Entry) {
        val list = history(c).toMutableList()
        list.add(e)
        val keep = if (list.size > 500) list.takeLast(500) else list
        sp(c).edit().putString("hist", keep.joinToString("\n") { "${it.time}|${it.delta}|${it.kind}" }).apply()
    }

    /** Son işlemi geri al; geri alınan işlemi döndürür */
    fun undoLast(c: Context): Entry? {
        val list = history(c).toMutableList()
        if (list.isEmpty()) return null
        val last = list.removeAt(list.size - 1)
        var nv = saved(c) - last.delta
        if (nv < 0) nv = 0
        sp(c).edit()
            .putLong("saved", nv)
            .putString("hist", list.joinToString("\n") { "${it.time}|${it.delta}|${it.kind}" })
            .apply()
        return last
    }

    fun money(v: Long): String = NumberFormat.getIntegerInstance(TR).format(v) + " ₺"

    fun pct(p: Double): String {
        val shown = if (p >= 100.0) Math.floor(p) else if (p < 10.0) Math.floor(p * 10) / 10.0 else Math.floor(p)
        val txt = if (shown % 1.0 == 0.0) shown.toLong().toString() else String.format(TR, "%.1f", shown)
        return "%$txt"
    }

    fun date(t: Long): String = SimpleDateFormat("d MMM yyyy, HH:mm", TR).format(Date(t))

    /** "182.500", "182500", "182,500" gibi yazımları sayıya çevirir */
    fun parse(s: String): Long {
        val digits = s.filter { it.isDigit() }
        if (digits.isEmpty()) return 0
        return if (digits.length > 15) 0 else digits.toLong()
    }
}
