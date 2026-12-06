package com.birikim.widget

import android.content.Context
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar

/** Widget'ın altındaki söz: metin + kaynak satırı */
data class Quote(val text: String, val source: String)

object Quotes {

    // Ayet mealleri; kaynak satırında sure adı ve ayet numarası yazar.
    private val AYET = listOf(
        Quote("Ey iman edenler! Sabır ve namaz ile Allah'tan yardım dileyin. Şüphesiz Allah sabredenlerle beraberdir.", "Bakara Suresi, 153. ayet · meal"),
        Quote("Şüphesiz güçlükle beraber bir kolaylık vardır. Evet, güçlükle beraber bir kolaylık vardır.", "İnşirah Suresi, 5-6. ayetler · meal"),
        Quote("İnsan için ancak çalıştığının karşılığı vardır.", "Necm Suresi, 39. ayet · meal"),
        Quote("Elini boynuna bağlı kılma, büsbütün de açıp saçma; sonra kınanır, pişman olursun.", "İsrâ Suresi, 29. ayet · meal"),
        Quote("Onlar harcadıkları zaman ne israf ederler ne de cimrilik ederler; harcamaları bu ikisi arasında dengeli olur.", "Furkan Suresi, 67. ayet · meal"),
        Quote("Yiyin, için, fakat israf etmeyin. Çünkü Allah israf edenleri sevmez.", "A'râf Suresi, 31. ayet · meal"),
        Quote("Kim Allah'a karşı gelmekten sakınırsa Allah ona bir çıkış yolu açar ve onu ummadığı yerden rızıklandırır.", "Talâk Suresi, 2-3. ayetler · meal"),
        Quote("Kim Allah'a tevekkül ederse, O ona yeter.", "Talâk Suresi, 3. ayet · meal"),
        Quote("Bir toplum kendi durumunu değiştirmedikçe Allah onların durumunu değiştirmez.", "Ra'd Suresi, 11. ayet · meal"),
        Quote("Allah hiç kimseyi gücünün yetmediği bir şeyle yükümlü kılmaz.", "Bakara Suresi, 286. ayet · meal"),
        Quote("De ki: Çalışın! Allah da, Peygamberi de, müminler de yaptıklarınızı görecektir.", "Tevbe Suresi, 105. ayet · meal"),
        Quote("Namaz kılınınca yeryüzüne dağılın ve Allah'ın lütfundan rızık arayın.", "Cuma Suresi, 10. ayet · meal"),
        Quote("Ey iman edenler! Sabredin, sabırda yarışın, nöbetleşe birbirinizi koruyun.", "Âl-i İmrân Suresi, 200. ayet · meal")
    )

    // Atasözleri ve benzetmeler
    private val BENZETME = listOf(
        Quote("Damlaya damlaya göl olur.", "Atasözü"),
        Quote("Sakla samanı, gelir zamanı.", "Atasözü"),
        Quote("Ak akçe kara gün içindir.", "Atasözü"),
        Quote("Ayağını yorganına göre uzat.", "Atasözü"),
        Quote("Birikim bir fidan gibidir: ilk yıllar yavaş büyür, kökü sağlamlaşınca gölgesi genişler.", "Benzetme"),
        Quote("Eklediğin her para, senin yerine çalışan küçük bir işçidir. İşçi çoğaldıkça sen daha az yorulursun.", "Benzetme"),
        Quote("Tek tuğla küçük görünür, ama her ev tuğla tuğla yükselir.", "Benzetme"),
        Quote("Hedef bir zirve gibidir: aşağıdan bakınca uzak, adım saydıkça yakın.", "Benzetme"),
        Quote("Harcamak akan sudur, biriktirmek baraj kurmaktır. Baraj dolunca ışık yakar.", "Benzetme"),
        Quote("Kumbara bir tohum torbasıdır; bugün ektiğini yarın hasat edersin.", "Benzetme")
    )

    // Finansal özgürlük ve motivasyon
    private val MOTIVASYON = listOf(
        Quote("Önce kendine öde: para eline geçince ilk pay birikime, kalanı harcamaya.", "Finansal özgürlük"),
        Quote("Zenginlik çok kazanmak değil, kazandığının bir kısmını tutabilmektir.", "Finansal özgürlük"),
        Quote("Finansal özgürlük, ay sonunu değil yıl sonunu düşünmekle başlar.", "Finansal özgürlük"),
        Quote("Bugün ertelediğin küçük bir istek, yarın kimseye muhtaç olmamanın tuğlasıdır.", "Motivasyon"),
        Quote("Küçük harcamalar sessizdir: her gün bir kahve, bir yılın sonunda bir tatile denk gelebilir.", "Finansal özgürlük"),
        Quote("Bileşik getiri sabır ister: kazancın da kazanç getirmeye başlayınca birikim hızlanır.", "Finansal özgürlük"),
        Quote("Pahalı borcun faizi birikimin tersine çalışır; önce onu kapatmak en garanti kazançtır.", "Finansal özgürlük"),
        Quote("Acil durum fonu, hayatın sürprizlerine karşı kalkanındır. Genelde 3-6 aylık gider kadar tutulması önerilir.", "Yaygın kişisel finans önerisi"),
        Quote("%4 kuralı: Yıllık giderinin yaklaşık 25 katı birikimi olan kişi, her yıl birikiminin %4'ünü çekerek uzun süre geçinebilir.", "Trinity Çalışması, 1998 (ABD piyasa verileriyle)"),
        Quote("Disiplin, ne istediğinle en çok ne istediğin arasında seçim yapmaktır.", "Motivasyon")
    )

    /** O günün sözü: kategori sırayla döner (ayet → istatistik → benzetme → motivasyon) */
    fun today(c: Context): Quote {
        val idx = (LocalDate.now().toEpochDay() + Store.quoteShift(c)).toInt()
        val stats = stats(c)
        val cats = if (stats.isEmpty()) listOf(AYET, BENZETME, MOTIVASYON)
                   else listOf(AYET, stats, BENZETME, MOTIVASYON)
        val cat = cats[Math.floorMod(idx, cats.size)]
        val round = Math.floorDiv(idx, cats.size)
        return cat[Math.floorMod(round, cat.size)]
    }

    /** Kendi verinden hesaplanan istatistikler (sadece gerçek veriler) */
    fun stats(c: Context): List<Quote> {
        val target = Store.target(c)
        val saved = Store.saved(c)
        if (target <= 0L) return emptyList()
        val p = Store.percent(c)
        val left = target - saved
        val src = "Senin istatistiğin"
        val out = ArrayList<Quote>()

        if (left <= 0) {
            out.add(Quote("Hedefe ulaştın! Bu birikim senin sabrının eseri. Yeni bir hedef koymanın tam zamanı.", src))
            return out
        }

        out.add(Quote("Hedefin ${Store.pct(p)} kadarını tamamladın. Geriye ${Store.money(left)} kaldı.", src))

        val marks = intArrayOf(10, 25, 50, 75, 90, 100)
        val next = marks.firstOrNull { it > p }
        if (next != null) {
            val need = Math.ceil(target * next / 100.0).toLong() - saved
            if (need > 0) out.add(Quote("Bir sonraki durak %$next. Oraya ${Store.money(need)} uzaktasın.", src))
        }

        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000
        val moves = Store.history(c).filter { it.kind != 'D' }
        val adds = moves.filter { it.delta > 0 }
        val last30 = adds.filter { it.time >= now - 30 * day }.sumOf { it.delta }
        if (last30 > 0) out.add(Quote("Son 30 günde ${Store.money(last30)} biriktirdin.", src))
        if (adds.size >= 2) out.add(Quote("Şimdiye kadar ${adds.size} kez para ekledin. Her biri hedefe bir adım.", src))

        // Hız tahmini: en az 30 günlük ekle/çıkar geçmişi varsa
        if (moves.isNotEmpty()) {
            val span = now - moves.first().time
            val net = moves.sumOf { it.delta }
            if (span >= 30 * day && net > 0) {
                val perMonth = net.toDouble() / (span.toDouble() / (30.44 * day))
                val months = Math.ceil(left / perMonth).toInt()
                if (months in 1..600) {
                    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, months) }
                    val when_ = SimpleDateFormat("MMMM yyyy", Store.TR).format(cal.time)
                    out.add(Quote("Ayda ortalama ${Store.money(perMonth.toLong())} biriktiriyorsun. Bu hızla hedefe yaklaşık $months ayda, $when_ civarı ulaşırsın.", src))
                }
            }
        }

        val perDay = Math.ceil(left / 365.0).toLong()
        out.add(Quote("Kalan tutarı 1 yılda tamamlamak için günde ${Store.money(perDay)} ayırman yeterli.", src))
        return out
    }
}
