package io.github.enessen.cepelektrik.core.calc

import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * AG kısa devre akımı (short-circuit current), empedans yöntemi.
 * Schneider Electric Electrical Installation Guide bölüm G-4 / IEC 60909-0 basitleştirilmiş yaklaşım.
 *
 *  Şebeke (upstream):  Za = U20² / Ssc,  Xa = 0,995·Za,  Ra = 0,1·Xa
 *  Trafo:              Ztr = (uk/100)·U20² / Sn,  Rtr = Pk·U20² / Sn²  (Pk yoksa Rtr ≈ 0,3·Ztr varsayımı)
 *  Kablo:              R = ρ20·L / (S·n),  X = λ·L / n    (ρ20 = 18,51 mΩ·mm²/m Cu, maksimum Isc için)
 *  Isc3 = U20 / (√3 · √(ΣR² + ΣX²))
 *
 * Minimum hata akımı, TN sistem, geleneksel yöntem (conventional method, EIG F-6.3):
 *  Ia ≈ 0,8·U0·Sph / (ρ·(1 + m)·L),  m = Sph / SPE,  ρ = 22,5 mΩ·mm²/m (Cu, işletme sıcaklığı)
 */
object ShortCircuit {

    /** Maksimum kısa devre akımı için 20 °C özdirenç (Ω·mm²/m). */
    private fun rhoMax(c: Conductor) = if (c == Conductor.CU) 0.01851 else 0.0294
    /** Minimum hata akımı için işletme sıcaklığı özdirenci (Ω·mm²/m). */
    private fun rhoMin(c: Conductor) = if (c == Conductor.CU) 0.0225 else 0.036

    data class Source(
        val transformerKva: Double = 1000.0,
        val ukPercent: Double = 6.0,
        /** Trafo yük (bakır) kayıpları W; boşsa varsayım kullanılır. */
        val copperLossW: Double? = null,
        /** Boşta sekonder hat gerilimi U20 (V). */
        val u20V: Double = 410.0,
        /** OG şebekesinin kısa devre gücü (MVA). */
        val networkMva: Double = 500.0,
    )

    data class Cable(
        val lengthM: Double,
        val sectionMm2: Double,
        val parallel: Int = 1,
        val conductor: Conductor = Conductor.CU,
        val peSectionMm2: Double? = null,
    )

    data class Result(
        val iscTransformerKa: Double,
        val iscEndKa: Double,
        val rTotalMOhm: Double,
        val xTotalMOhm: Double,
        /** TN sistemde hat sonu min. faz-PE hata akımı (A); PE kesiti verilmediyse null. */
        val minFaultA: Double?,
        val assumedTransformerR: Boolean,
    )

    fun calculate(src: Source, cable: Cable?): Result {
        requirePositive("Trafo gücü", src.transformerKva)
        requireIn("uk", src.ukPercent, 1.0, 20.0)
        requirePositive("U20", src.u20V)
        requirePositive("Şebeke Ssc", src.networkMva)

        val u2 = src.u20V * src.u20V
        val za = u2 / (src.networkMva * 1e6)
        val xa = 0.995 * za
        val ra = 0.1 * xa

        val sn = src.transformerKva * 1000.0
        val ztr = src.ukPercent / 100.0 * u2 / sn
        val rtr = src.copperLossW?.let { it * u2 / (sn * sn) } ?: (0.3 * ztr)
        require(rtr < ztr) { "Trafo kayıpları uk ile tutarsız (R ≥ Z)" }
        val xtr = sqrt(ztr * ztr - rtr * rtr)

        val r0 = ra + rtr
        val x0 = xa + xtr
        val isc0 = src.u20V / (SQRT3 * hypot(r0, x0))

        var r = r0
        var x = x0
        var minFault: Double? = null
        if (cable != null) {
            requirePositive("Kablo uzunluğu", cable.lengthM)
            requirePositive("Kablo kesiti", cable.sectionMm2)
            require(cable.parallel >= 1) { "Paralel kablo sayısı ≥ 1 olmalı" }
            r += rhoMax(cable.conductor) * cable.lengthM / (cable.sectionMm2 * cable.parallel)
            x += VoltageDrop.DEFAULT_REACTANCE_OHM_PER_M * cable.lengthM / cable.parallel
            cable.peSectionMm2?.let { spe ->
                requirePositive("PE kesiti", spe)
                // U0: anma faz-nötr gerilimi (U20 = 410 V boşta → Un = 400 V)
                minFault = minFaultTn(src.u20V * 400.0 / 410.0 / SQRT3, cable.sectionMm2 * cable.parallel, spe, cable.lengthM, cable.conductor)
            }
        }
        return Result(
            iscTransformerKa = isc0 / 1000.0,
            iscEndKa = src.u20V / (SQRT3 * hypot(r, x)) / 1000.0,
            rTotalMOhm = r * 1000.0,
            xTotalMOhm = x * 1000.0,
            minFaultA = minFault,
            assumedTransformerR = src.copperLossW == null,
        )
    }

    /** Geleneksel yöntem: Ia = 0,8·U0·Sph / (ρ·(1+m)·L). U0 ≈ 230 V. */
    fun minFaultTn(u0V: Double, phaseMm2: Double, peMm2: Double, lengthM: Double, conductor: Conductor = Conductor.CU): Double {
        val m = phaseMm2 / peMm2
        return 0.8 * u0V * phaseMm2 / (rhoMin(conductor) * (1 + m) * lengthM)
    }

    /** Koruma cihazının açabileceği en uzun hat (TN): Lmax = 0,8·U0·Sph / (ρ·(1+m)·Ia). */
    fun maxLengthTn(u0V: Double, phaseMm2: Double, peMm2: Double, tripCurrentA: Double, conductor: Conductor = Conductor.CU): Double {
        val m = phaseMm2 / peMm2
        return 0.8 * u0V * phaseMm2 / (rhoMin(conductor) * (1 + m) * tripCurrentA)
    }

    /**
     * Kısa devre ısıl dayanımı (IEC 60364-4-43, 434.5.2): k²·S² ≥ I²·t → S_min = I·√t / k.
     * k (Tablo 43A): Cu-PVC 115, Cu-XLPE 143, Al-PVC 76, Al-XLPE 94.
     */
    fun kFactor(conductor: Conductor, insulation: AmpacityTables.Insulation): Double = when (conductor) {
        Conductor.CU -> if (insulation == AmpacityTables.Insulation.PVC) 115.0 else 143.0
        Conductor.AL -> if (insulation == AmpacityTables.Insulation.PVC) 76.0 else 94.0
    }

    fun minSectionThermal(iscA: Double, timeS: Double, k: Double): Double {
        requirePositive("Isc", iscA)
        requirePositive("Süre", timeS)
        return iscA * sqrt(timeS) / k
    }
}

/**
 * Koruma cihazı seçimi (MCB / MCCB), IEC 60364-4-43 madde 433.1 ve 434.
 *  - Ib ≤ In ≤ Iz
 *  - Kesme kapasitesi Icu ≥ montaj noktasındaki Isc3
 */
object ProtectionSelector {

    val MCB_RATINGS = listOf(6, 10, 13, 16, 20, 25, 32, 40, 50, 63, 80, 100, 125)
    val MCCB_RATINGS = listOf(160, 200, 250, 320, 400, 500, 630, 800, 1000, 1250, 1600)
    val MCB_BREAKING_KA = listOf(6.0, 10.0, 15.0, 25.0)
    val MCCB_BREAKING_KA = listOf(25.0, 36.0, 50.0, 70.0, 100.0)

    enum class Load(val label: String, val curve: String) {
        RESISTIVE("Aydınlatma / rezistif", "B"),
        GENERAL("Genel / küçük motor", "C"),
        INRUSH("Yüksek ani akım (trafo, büyük motor)", "D"),
    }

    data class Result(
        val deviceType: String,
        val ratedA: Int,
        val curve: String?,
        val minBreakingKa: Double?,
        val iscKa: Double,
        /** Iz verildiyse In ≤ Iz kontrolü. */
        val cableOk: Boolean?,
        val notes: List<String>,
    )

    fun select(designCurrentA: Double, iscKa: Double, load: Load, cableIzA: Double? = null): Result {
        requirePositive("Ib", designCurrentA)
        requirePositive("Isc", iscKa)
        val notes = mutableListOf<String>()
        val mcb = MCB_RATINGS.firstOrNull { it >= designCurrentA }
        val (type, rating, breaking, curve) = if (mcb != null) {
            val b = MCB_BREAKING_KA.firstOrNull { it >= iscKa }
            if (b == null) notes += "Isc ${"%.1f".format(iscKa)} kA, MCB kesme kapasitesini aşıyor: MCCB veya kaskad (back-up) koruma kullan."
            Quad("MCB (IEC 60898-1)", mcb, b, load.curve)
        } else {
            val m = MCCB_RATINGS.firstOrNull { it >= designCurrentA }
                ?: throw IllegalArgumentException("Ib 1600 A üzerinde: ACB (hava devre kesici) gerekir")
            val b = MCCB_BREAKING_KA.firstOrNull { it >= iscKa }
            if (b == null) notes += "Isc 100 kA'yı aşıyor: üretici kaskad tablolarına bak."
            notes += "MCCB'de termik (Ir) ve manyetik (Im) ayarı yüke göre yapılır; In çerçeve akımıdır."
            Quad("MCCB (IEC 60947-2)", m, b, null)
        }
        val cableOk = cableIzA?.let { rating <= it }
        if (cableOk == false) notes += "In ($rating A) > Iz (${"%.0f".format(cableIzA)} A): kabloyu büyüt."
        if (load == Load.GENERAL && designCurrentA > 32) notes += "Motor yükünde motor koruma şalteri veya kontaktör + termik tercih edilir."
        return Result(type, rating, curve, breaking, iscKa, cableOk, notes)
    }

    private data class Quad(val a: String, val b: Int, val c: Double?, val d: String?)
}
