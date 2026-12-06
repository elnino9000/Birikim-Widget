package com.birikim.widget

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Widget'taki Ekle / Çıkar düğmesine basınca açılan küçük pencere */
class AmountActivity : Activity() {

    companion object { const val EXTRA_ADD = "add" }

    private var d = 1f
    private var add = true
    private lateinit var input: EditText
    private lateinit var preview: TextView
    private lateinit var title: TextView
    private lateinit var tabAdd: TextView
    private lateinit var tabSub: TextView
    private lateinit var saveBtn: TextView

    private fun dp(v: Int) = (v * d).toInt()

    private fun round(color: Int, r: Int, stroke: Int = 0) = GradientDrawable().apply {
        cornerRadius = dp(r).toFloat()
        setColor(color)
        if (stroke != 0) setStroke(dp(1), stroke)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        d = resources.displayMetrics.density
        add = intent.getBooleanExtra(EXTRA_ADD, true)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)

        val outer = FrameLayout(this).apply {
            setOnClickListener { finish() }
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF1A2236.toInt(), 0xFF0B1020.toInt())
            ).apply { cornerRadius = dp(28).toFloat(); setStroke(dp(1), 0x33FFFFFF) }
            isClickable = true
        }
        outer.addView(card, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))

        title = TextView(this).apply {
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        card.addView(title)
        card.addView(TextView(this).apply {
            text = "Şu an: ${Store.money(Store.saved(this@AmountActivity))}  ·  ${Store.pct(Store.percent(this@AmountActivity))}"
            textSize = 15f
            setTextColor(0xCCFFFFFF.toInt())
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(14))
        })

        // Ekle / Çıkar seçici
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = round(0x1FFFFFFF, 16)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        tabAdd = tab("＋ Ekle") { add = true; refresh() }
        tabSub = tab("－ Çıkar") { add = false; refresh() }
        tabs.addView(tabAdd, LinearLayout.LayoutParams(0, dp(42), 1f))
        tabs.addView(tabSub, LinearLayout.LayoutParams(0, dp(42), 1f))
        card.addView(tabs)

        input = EditText(this).apply {
            hint = "Tutar"
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setHintTextColor(0x55FFFFFF)
            inputType = InputType.TYPE_CLASS_NUMBER
            gravity = Gravity.CENTER
            setSingleLine(true)
            background = round(0x14FFFFFF, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) { refresh() }
            })
        }
        card.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) })

        preview = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }
        card.addView(preview)

        // Hızlı tutarlar
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (v in longArrayOf(100, 500, 1000, 5000)) {
            val chip = TextView(this).apply {
                text = "+" + java.text.NumberFormat.getIntegerInstance(Store.TR).format(v)
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF5EEAD4.toInt())
                gravity = Gravity.CENTER
                background = round(0x1A5EEAD4, 14, 0x555EEAD4)
                setOnClickListener {
                    val cur = Store.parse(input.text.toString())
                    input.setText((cur + v).toString())
                    input.setSelection(input.text.length)
                }
            }
            chips.addView(chip, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginStart = dp(3); marginEnd = dp(3) })
        }
        card.addView(chips)

        saveBtn = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setOnClickListener { save() }
        }
        card.addView(saveBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply { topMargin = dp(16) })

        setContentView(outer)
        refresh()
        input.requestFocus()
    }

    private fun tab(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setOnClickListener { onClick() }
    }

    private fun refresh() {
        title.text = if (add) "Para ekle" else "Para çıkar"
        tabAdd.background = if (add) round(0xFF22C55E.toInt(), 13) else null
        tabAdd.setTextColor(if (add) Color.WHITE else 0x99FFFFFF.toInt())
        tabSub.background = if (!add) round(0xFFEF4444.toInt(), 13) else null
        tabSub.setTextColor(if (!add) Color.WHITE else 0x99FFFFFF.toInt())
        saveBtn.text = if (add) "Ekle" else "Çıkar"
        saveBtn.background = if (add)
            GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(0xFF22C55E.toInt(), 0xFF14B8A6.toInt())).apply { cornerRadius = dp(18).toFloat() }
        else round(0xFFEF4444.toInt(), 18)

        val amt = Store.parse(input.text.toString())
        if (amt <= 0) {
            preview.text = "Tutarı yaz veya aşağıdan seç"
            preview.setTextColor(0x80FFFFFF.toInt())
            return
        }
        val saved = Store.saved(this)
        val target = Store.target(this)
        var after = if (add) saved + amt else saved - amt
        if (after < 0) after = 0
        val p = if (target > 0) after * 100.0 / target else 0.0
        preview.text = "${Store.money(amt)}  →  yeni birikim ${Store.money(after)}" +
            (if (target > 0) "  (${Store.pct(p)})" else "")
        preview.setTextColor(if (add) 0xFF86EFAC.toInt() else 0xFFFCA5A5.toInt())
    }

    private fun save() {
        val amt = Store.parse(input.text.toString())
        if (amt <= 0) {
            Toast.makeText(this, "Önce tutar yaz", Toast.LENGTH_SHORT).show()
            return
        }
        val before = Store.percent(this)
        if (!add && amt > Store.saved(this)) {
            Toast.makeText(this, "Birikimden fazlası çıkarılamaz, sıfıra indirildi", Toast.LENGTH_LONG).show()
        }
        Store.change(this, if (add) amt else -amt)
        WidgetProvider.updateAll(this)
        val now = Store.percent(this)
        val msg = if (before < 100.0 && now >= 100.0) "Tebrikler! Hedefe ulaştın 🎉"
                  else "${Store.money(Store.saved(this))}  ·  ${Store.pct(now)}"
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        finish()
    }
}
