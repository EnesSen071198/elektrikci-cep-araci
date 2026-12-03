package io.github.enessen.cepelektrik.core.calc

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos

/**
 * Reaktif güç kompanzasyonu (power factor correction).
 *
 *   Qc = P · (tanφ1 − tanφ2)
 *   Üçgen (delta) bağlı kondansatör, faz başına: C = Qc / (3 · ω · U²)
 *   Yıldız (star) bağlı, faz başına:            C = Qc / (ω · U²)
 *   Kondansatör hat akımı:                      Ic = Qc / (√3 · U)
 */
object Compensation {

    /**
     * Endüktif reaktif / aktif enerji oranı sınırı (%). Türkiye'de EPDK düzenlemesi
     * (Elektrik Piyasası Tüketici Hizmetleri Yönetmeliği) kapsamındaki değerdir.
     * DOĞRULANMADI: tesisin bağlantı gücüne ve güncel mevzuata göre değişebilir; dağıtım şirketine teyit ettir.
     */
    const val TR_INDUCTIVE_RATIO_LIMIT_PERCENT = 20.0
    const val TR_CAPACITIVE_RATIO_LIMIT_PERCENT = 15.0
    const val TR_LIMITS_VERIFIED = false

    enum class Connection { DELTA, STAR }

    data class Input(
        val activePowerKw: Double,
        val cosPhiNow: Double,
        val cosPhiTarget: Double = 0.98,
        val voltageV: Double = 400.0,
        val frequencyHz: Double = 50.0,
        val connection: Connection = Connection.DELTA,
    )

    data class Result(
        val requiredKvar: Double,
        val capacitancePerPhaseUf: Double,
        val capacitorLineCurrentA: Double,
        val reactiveRatioBeforePercent: Double,
        val reactiveRatioAfterPercent: Double,
        /** Kompanzasyon sonrası görünür güçteki azalma (%), aynı aktif güçte. */
        val apparentPowerReductionPercent: Double,
    )

    fun calculate(input: Input): Result {
        requirePositive("Aktif güç", input.activePowerKw)
        requireIn("Mevcut cosφ", input.cosPhiNow, 0.1, 1.0)
        requireIn("Hedef cosφ", input.cosPhiTarget, 0.1, 1.0)
        require(input.cosPhiTarget > input.cosPhiNow) { "Hedef cosφ mevcut değerden büyük olmalı" }
        requirePositive("Gerilim", input.voltageV)

        val t1 = tanPhi(input.cosPhiNow)
        val t2 = tanPhi(input.cosPhiTarget)
        val qcKvar = input.activePowerKw * (t1 - t2)
        val omega = 2 * PI * input.frequencyHz
        val u2 = input.voltageV * input.voltageV
        val cFarad = when (input.connection) {
            Connection.DELTA -> qcKvar * 1000.0 / (3 * omega * u2)
            Connection.STAR -> qcKvar * 1000.0 / (omega * u2)
        }
        return Result(
            requiredKvar = qcKvar,
            capacitancePerPhaseUf = cFarad * 1e6,
            capacitorLineCurrentA = qcKvar * 1000.0 / (SQRT3 * input.voltageV),
            reactiveRatioBeforePercent = t1 * 100.0,
            reactiveRatioAfterPercent = t2 * 100.0,
            apparentPowerReductionPercent = (1.0 - input.cosPhiNow / input.cosPhiTarget) * 100.0,
        )
    }

    /** Sayaç okumalarından reaktif oran ve ortalama cosφ (fatura kontrolü). */
    data class MeterResult(val ratioPercent: Double, val averageCosPhi: Double, val overLimit: Boolean)

    fun fromMeter(activeKwh: Double, inductiveKvarh: Double): MeterResult {
        requirePositive("Aktif enerji", activeKwh)
        require(inductiveKvarh >= 0) { "Reaktif enerji negatif olamaz" }
        val ratio = inductiveKvarh / activeKwh
        return MeterResult(
            ratioPercent = ratio * 100.0,
            averageCosPhi = cos(atan(ratio)),
            overLimit = ratio * 100.0 > TR_INDUCTIVE_RATIO_LIMIT_PERCENT,
        )
    }
}
