package com.birikim.widget

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private var d = 1f
    private lateinit var root: LinearLayout

    private fun dp(v: Int) = (v * d).toInt()
    private fun lp(h: Int = ViewGroup.LayoutParams.WRAP_CONTENT, top: Int = 0) =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h).apply { topMargin = dp(top) }

    private fun cardBg() = GradientDrawable().apply {
        cornerRadius = dp(24).toFloat()
        setColor(0x14FFFFFF)
        setStroke(dp(1), 0x1FFFFFFF)
    }

    private fun label(t: String, size: Float = 13f, color: Int = 0x99FFFFFF.toInt()) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(color)
        typeface = Typeface.DEFAULT_BOLD
    }

    private fun field(hint: String, value: String, number: Boolean) = EditText(this).apply {
        setText(value)
        this.hint = hint
        textSize = 20f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setHintTextColor(0x66FFFFFF)
        setSingleLine(true)
        if (number) inputType = InputType.TYPE_CLASS_NUMBER
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(0x1FFFFFFF) }
    }

    private fun button(t: String, colors: IntArray, onClick: () -> Unit) = TextView(this).apply {
        text = t
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = if (colors.size > 1)
            GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply { cornerRadius = dp(18).toFloat() }
        else GradientDrawable().apply { cornerRadius = dp(18).toFloat(); setColor(colors[0]) }
        setOnClickListener { onClick() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        d = resources.displayMetrics.density
        val scroll = ScrollView(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF050814.toInt(), 0xFF0B1528.toInt(), 0xFF07261F.toInt())
            )
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(48), dp(18), dp(40))
        }
        scroll.addView(root, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        root.removeAllViews()
        val target = Store.target(this)
        val saved = Store.saved(this)

        root.addView(label("Birikim", 32f, Color.WHITE))
        root.addView(label(Store.name(this), 16f, 0xFFFACC15.toInt()).apply { setPadding(0, dp(2), 0, dp(14)) })

        // Halka + rakamlar
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = cardBg()
        }
        top.addView(ImageView(this).apply { setImageBitmap(Ring.make(Store.percent(this@MainActivity), 420)) },
            LinearLayout.LayoutParams(dp(140), dp(140)))
        val nums = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, 0, 0) }
        nums.addView(label("Biriken", 13f))
        nums.addView(label(Store.money(saved), 26f, Color.WHITE))
        nums.addView(label("Hedef", 13f).apply { setPadding(0, dp(8), 0, 0) })
        nums.addView(label(if (target > 0) Store.money(target) else "Henüz yok", 18f, 0xE6FFFFFF.toInt()))
        if (target > 0 && target > saved) {
            nums.addView(label("Kalan", 13f).apply { setPadding(0, dp(8), 0, 0) })
            nums.addView(label(Store.money(target - saved), 18f, 0xFF5EEAD4.toInt()))
        }
        top.addView(nums, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(top, lp())

        // Ekle / Çıkar
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("＋ Para ekle", intArrayOf(0xFF22C55E.toInt(), 0xFF14B8A6.toInt())) { openAmount(true) },
            LinearLayout.LayoutParams(0, dp(56), 1f).apply { marginEnd = dp(6) })
        row.addView(button("－ Para çıkar", intArrayOf(0xFFEF4444.toInt())) { openAmount(false) },
            LinearLayout.LayoutParams(0, dp(56), 1f).apply { marginStart = dp(6) })
        root.addView(row, lp(top = 14))

        // Günün sözü
        val q = Quotes.today(this)
        val qc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = cardBg()
        }
        qc.addView(label("İlerleme", 13f, 0xFFFACC15.toInt()))
        qc.addView(ImageView(this).apply { setImageBitmap(Bar.make(Store.percent(this@MainActivity), 1000, 84)); adjustViewBounds = true; setPadding(0, dp(10), 0, dp(4)) }, lp())
        qc.addView(label(q.text, 18f, Color.WHITE).apply { setPadding(0, dp(6), 0, dp(4)) })
        qc.addView(label("Sonraki bilgi ›", 15f, 0xFFFACC15.toInt()).apply {
            gravity = Gravity.END
            setPadding(0, dp(10), 0, 0)
            setOnClickListener { Store.nextQuote(this@MainActivity); WidgetProvider.updateAll(this@MainActivity); render() }
        })
        root.addView(qc, lp(top = 14))

        // Hedef ayarları
        val gc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            background = cardBg()
        }
        gc.addView(label("Hedef ayarları", 18f, Color.WHITE))
        gc.addView(label("Hedefin adı", 13f).apply { setPadding(0, dp(12), 0, dp(4)) })
        val nameF = field("Örn: Ev peşinatı", Store.name(this), false)
        gc.addView(nameF, lp())
        gc.addView(label("Hedef tutar (₺)", 13f).apply { setPadding(0, dp(12), 0, dp(4)) })
        val targetF = field("Örn: 500000", if (target > 0) target.toString() else "", true)
        gc.addView(targetF, lp())
        gc.addView(label("Şu anki birikimin (₺) — kenardaki paran", 13f).apply { setPadding(0, dp(12), 0, dp(4)) })
        val savedF = field("Örn: 120000", if (saved > 0) saved.toString() else "", true)
        gc.addView(savedF, lp())
        gc.addView(button("Kaydet", intArrayOf(0xFF2563EB.toInt(), 0xFF7C3AED.toInt())) {
            val t = Store.parse(targetF.text.toString())
            if (t <= 0) {
                Toast.makeText(this, "Hedef tutarı yaz", Toast.LENGTH_SHORT).show()
                return@button
            }
            Store.setGoal(this, nameF.text.toString().trim(), t)
            Store.setSaved(this, Store.parse(savedF.text.toString()))
            WidgetProvider.updateAll(this)
            Toast.makeText(this, "Kaydedildi", Toast.LENGTH_SHORT).show()
            render()
        }, lp(dp(54), 16))
        root.addView(gc, lp(top = 14))

        // Geçmiş
        val hist = Store.history(this).reversed()
        val hc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = cardBg()
        }
        hc.addView(label("Son işlemler", 18f, Color.WHITE))
        if (hist.isEmpty()) {
            hc.addView(label("Henüz işlem yok.", 15f).apply { setPadding(0, dp(8), 0, 0) })
        } else {
            for (e in hist.take(30)) {
                val line = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, dp(10), 0, 0)
                }
                val kind = when (e.kind) { 'E' -> "Eklendi"; 'C' -> "Çıkarıldı"; else -> "Elle düzeltme" }
                val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                left.addView(label(kind, 15f, Color.WHITE))
                left.addView(label(Store.date(e.time), 12f))
                line.addView(left, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val sign = if (e.delta >= 0) "+" else "−"
                line.addView(label(sign + Store.money(Math.abs(e.delta)), 17f,
                    if (e.delta >= 0) 0xFF4ADE80.toInt() else 0xFFF87171.toInt()))
                hc.addView(line)
            }
            hc.addView(label("Son işlemi geri al", 15f, 0xFFF87171.toInt()).apply {
                gravity = Gravity.END
                setPadding(0, dp(14), 0, 0)
                setOnClickListener { confirmUndo() }
            })
        }
        root.addView(hc, lp(top = 14))

        root.addView(label(
            "Widget'ı ana ekrana eklemek için: ana ekranda boş bir yere uzun bas → Widget'lar → Birikim.\n\n" +
            "Widget'ta ＋ ve － ile para ekleyip çıkarırsın. Alttaki bilgiye dokununca sıradaki gelir; her gün kendiliğinden de değişir. " +
            "Halkaya dokununca bu ekran açılır. Bilgiler sadece bu telefonda durur.", 14f
        ).apply { setPadding(dp(4), dp(18), dp(4), 0) })
    }

    private fun openAmount(add: Boolean) {
        if (Store.target(this) <= 0) {
            Toast.makeText(this, "Önce hedef tutarını kaydet", Toast.LENGTH_SHORT).show()
        }
        startActivity(Intent(this, AmountActivity::class.java).putExtra(AmountActivity.EXTRA_ADD, add))
    }

    private fun confirmUndo() {
        val last = Store.history(this).lastOrNull() ?: return
        val sign = if (last.delta >= 0) "+" else "−"
        AlertDialog.Builder(this)
            .setTitle("Son işlem geri alınsın mı?")
            .setMessage("$sign${Store.money(Math.abs(last.delta))}  (${Store.date(last.time)})")
            .setPositiveButton("Geri al") { _, _ ->
                Store.undoLast(this)
                WidgetProvider.updateAll(this)
                render()
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }
}
