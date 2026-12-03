package io.github.enessen.cepelektrik.core.calc

import kotlin.math.abs

/** Üç fazlı gerilim / akım dengesizliği (NEMA MG 1 tanımı). */
object Unbalance {

    /** Dengesizlik % = ortalamadan en büyük sapma / ortalama × 100. */
    fun percent(a: Double, b: Double, c: Double): Double {
        requirePositive("Faz 1", a); requirePositive("Faz 2", b); requirePositive("Faz 3", c)
        val avg = (a + b + c) / 3.0
        return listOf(a, b, c).maxOf { abs(it - avg) } / avg * 100.0
    }

    /**
     * NEMA MG 1 Şekil 14-1 eğrisinden okunmuş yaklaşık güç düşürme katsayıları.
     * Eğri grafikten okunduğu için [DERATING_VERIFIED] = false.
     */
    private val CURVE = listOf(0.0 to 1.0, 1.0 to 0.98, 2.0 to 0.95, 3.0 to 0.88, 4.0 to 0.82, 5.0 to 0.75)
    const val DERATING_VERIFIED = false

    /** Gerilim dengesizliği için güç düşürme katsayısı; %5 üstünde motor çalıştırılması önerilmez → null. */
    fun deratingFactor(voltageUnbalancePercent: Double): Double? {
        requireIn("Dengesizlik", voltageUnbalancePercent, 0.0, 100.0)
        if (voltageUnbalancePercent > 5.0) return null
        val i = CURVE.indexOfLast { it.first <= voltageUnbalancePercent }.coerceAtMost(CURVE.size - 2)
        val (x0, y0) = CURVE[i]; val (x1, y1) = CURVE[i + 1]
        return y0 + (y1 - y0) * (voltageUnbalancePercent - x0) / (x1 - x0)
    }
}
