package io.github.enessen.cepelektrik.core.calc

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

/** Saha birim çeviricileri. */
object Converters {

    /** 1 hp (mekanik, imperial) = 745,7 W; 1 PS / BG (metrik beygir) = 735,5 W. */
    const val W_PER_HP = 745.699872
    const val W_PER_PS = 735.49875

    fun kwToHp(kw: Double) = kw * 1000.0 / W_PER_HP
    fun hpToKw(hp: Double) = hp * W_PER_HP / 1000.0
    fun kwToPs(kw: Double) = kw * 1000.0 / W_PER_PS

    fun cToF(c: Double) = c * 9.0 / 5.0 + 32.0
    fun fToC(f: Double) = (f - 32.0) * 5.0 / 9.0

    const val PSI_PER_BAR = 14.5037738
    fun barToPsi(bar: Double) = bar * PSI_PER_BAR
    fun psiToBar(psi: Double) = psi / PSI_PER_BAR

    // ---------------- AWG ↔ mm² (ASTM B258) ----------------

    /** AWG numarası; 0, 00, 000, 0000 için sırasıyla 0, -1, -2, -3. */
    fun awgDiameterMm(awg: Int): Double = 0.127 * 92.0.pow((36 - awg) / 39.0)

    fun awgAreaMm2(awg: Int): Double = PI / 4 * awgDiameterMm(awg).pow(2)

    fun awgLabel(awg: Int): String = if (awg > 0) "$awg AWG" else "${"0".repeat(1 - awg)} (${1 - awg}/0) AWG"

    val AWG_RANGE = (-3..30).toList()

    /** Kesite en yakın AWG (logaritmik olarak). */
    fun mm2ToNearestAwg(mm2: Double): Int {
        require(mm2 > 0)
        return AWG_RANGE.minBy { abs(log10(awgAreaMm2(it)) - log10(mm2)) }
    }

    /** IEC 60228 standart kesitleri. */
    val IEC_SECTIONS = listOf(0.5, 0.75, 1.0, 1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0, 120.0, 150.0, 185.0, 240.0, 300.0)

    /** AWG kesitini karşılayan en küçük IEC kesiti (eşit veya büyük). */
    fun iecEquivalentAtLeast(mm2: Double): Double? = IEC_SECTIONS.firstOrNull { it >= mm2 * 0.98 }

    // ---------------- Direnç renk kodu (IEC 60062) ----------------

    enum class Color(val label: String, val digit: Int?, val multiplierExp: Int?, val tolerancePercent: Double?) {
        BLACK("Siyah", 0, 0, null),
        BROWN("Kahverengi", 1, 1, 1.0),
        RED("Kırmızı", 2, 2, 2.0),
        ORANGE("Turuncu", 3, 3, null),
        YELLOW("Sarı", 4, 4, null),
        GREEN("Yeşil", 5, 5, 0.5),
        BLUE("Mavi", 6, 6, 0.25),
        VIOLET("Mor", 7, 7, 0.1),
        GREY("Gri", 8, 8, 0.05),
        WHITE("Beyaz", 9, 9, null),
        GOLD("Altın", null, -1, 5.0),
        SILVER("Gümüş", null, -2, 10.0),
    }

    data class Resistor(val ohms: Double, val tolerancePercent: Double?)

    /** 4 bant (2 rakam) veya 5 bant (3 rakam) + çarpan + tolerans. */
    fun decodeResistor(digits: List<Color>, multiplier: Color, tolerance: Color?): Resistor {
        require(digits.size in 2..3) { "2 veya 3 rakam bandı olmalı" }
        val n = digits.fold(0) { acc, c -> acc * 10 + requireNotNull(c.digit) { "${c.label} rakam bandı olamaz" } }
        val exp = requireNotNull(multiplier.multiplierExp)
        val tol = tolerance?.let { requireNotNull(it.tolerancePercent) { "${it.label} tolerans bandı olamaz" } }
        return Resistor(n * 10.0.pow(exp), tol)
    }

    /** Değeri 4 bant renk koduna çevirir (2 anlamlı rakam). Sonuç yuvarlanmış olabilir. */
    fun encodeResistor4(ohms: Double): List<Color> {
        require(ohms >= 0.1) { "0,1 Ω altı desteklenmiyor" }
        var exp = kotlin.math.floor(log10(ohms)).toInt() - 1
        var sig = (ohms / 10.0.pow(exp)).roundToInt()
        if (sig >= 100) { sig /= 10; exp += 1 }
        val digitColors = Color.entries.filter { it.digit != null }
        val mult = Color.entries.first { it.multiplierExp == exp }
        return listOf(digitColors[sig / 10], digitColors[sig % 10], mult)
    }

    fun formatOhms(ohms: Double): String = when {
        ohms >= 1e6 -> "${trim(ohms / 1e6)} MΩ"
        ohms >= 1e3 -> "${trim(ohms / 1e3)} kΩ"
        else -> "${trim(ohms)} Ω"
    }

    private fun trim(v: Double): String =
        if (v == kotlin.math.floor(v)) v.toLong().toString() else "%.2f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.')
}
