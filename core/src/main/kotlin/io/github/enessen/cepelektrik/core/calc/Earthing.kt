package io.github.enessen.cepelektrik.core.calc

import kotlin.math.PI
import kotlin.math.ln

/**
 * Topraklama (earthing) hesapları.
 *
 *  - Çubuk elektrot (rod), Dwight formülü: R = ρ / (2πL) · (ln(8L/d) − 1)
 *  - Yatay şerit (strip), yaklaşık: R ≈ 2ρ / L
 *  - TT sistemi (IEC 60364-4-41, 411.5.3): RA · IΔn ≤ 50 V
 *  - TN sistemi (IEC 60364-4-41, 411.4.4): Zs · Ia ≤ U0
 */
object Earthing {

    /** Tipik toprak özdirençleri (Ω·m), yaklaşık değerler — ölçüm yerine geçmez. */
    val TYPICAL_SOIL_RESISTIVITY: List<Pair<String, Double>> = listOf(
        "Bataklık" to 30.0,
        "Killi / balçık toprak" to 100.0,
        "Nemli kum" to 200.0,
        "Kuru kum" to 1000.0,
        "Taşlı toprak" to 3000.0,
    )

    fun rodResistance(soilOhmM: Double, lengthM: Double, diameterMm: Double): Double {
        requirePositive("Toprak özdirenci ρ", soilOhmM)
        requirePositive("Çubuk boyu", lengthM)
        requirePositive("Çubuk çapı", diameterMm)
        val d = diameterMm / 1000.0
        return soilOhmM / (2 * PI * lengthM) * (ln(8 * lengthM / d) - 1)
    }

    /**
     * n adet paralel çubuk, ideal (karşılıklı etki yok) değer R1/n.
     * Çubuklar arası mesafe < 2L ise gerçek değer belirgin şekilde yüksektir.
     */
    fun parallelRodsIdeal(singleRodOhm: Double, count: Int): Double {
        require(count >= 1)
        return singleRodOhm / count
    }

    fun stripResistanceApprox(soilOhmM: Double, lengthM: Double): Double {
        requirePositive("Toprak özdirenci ρ", soilOhmM)
        requirePositive("Şerit uzunluğu", lengthM)
        return 2 * soilOhmM / lengthM
    }

    /** TT: izin verilen en büyük topraklama direnci RA = 50 V / IΔn. */
    fun ttMaxEarthResistance(residualMa: Double, touchVoltageLimitV: Double = 50.0): Double {
        requirePositive("IΔn", residualMa)
        return touchVoltageLimitV / (residualMa / 1000.0)
    }

    /** Minyatür devre kesici (MCB) eğrisi; ani açma çarpanı üst sınırı (IEC 60898-1). */
    enum class McbCurve(val label: String, val magneticMultiplier: Double) {
        B("B (3–5 × In)", 5.0),
        C("C (5–10 × In)", 10.0),
        D("D (10–20 × In)", 20.0),
    }

    data class TnResult(val tripCurrentA: Double, val maxLoopImpedanceOhm: Double, val ok: Boolean?)

    /**
     * TN: Zs ≤ U0 / Ia. Ia = eğri çarpanı × In (ani açma bölgesinin üst sınırı).
     * Ölçülen Zs girilmişse geçti/kaldı döner. Ölçülen değer sıcak iletken için ~×1,2 marj ister (pratik kural).
     */
    fun tnLoopCheck(u0V: Double, ratedA: Double, curve: McbCurve, measuredZsOhm: Double? = null): TnResult {
        requirePositive("U0", u0V)
        requirePositive("In", ratedA)
        val ia = curve.magneticMultiplier * ratedA
        val zMax = u0V / ia
        return TnResult(ia, zMax, measuredZsOhm?.let { it <= zMax })
    }
}
