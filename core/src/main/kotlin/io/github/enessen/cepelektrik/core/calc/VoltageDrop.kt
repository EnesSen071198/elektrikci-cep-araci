package io.github.enessen.cepelektrik.core.calc

/**
 * Gerilim düşümü (voltage drop), IEC 60364-5-52 Ek G (G.52.2) formülü:
 *
 *   u = b · (ρ1 · L / S · cosφ + λ · L · sinφ) · Ib
 *   Δu% = 100 · u / U0
 *
 * b = 1 (trifaze), 2 (monofaze); ρ1 = 1,25 · ρ20; λ ≈ 0,08 mΩ/m (bilinmiyorsa);
 * U0 = faz-nötr gerilimi. Trifazede U0 = U / √3.
 */
object VoltageDrop {

    /** Kablo reaktansı varsayılanı (Ω/m), IEC 60364-5-52 G.52.2. */
    const val DEFAULT_REACTANCE_OHM_PER_M = 0.08e-3

    /** Ek G.52.1 sınır değerleri, kamu AG şebekesinden beslenen tesis (aydınlatma / diğer). */
    const val LIMIT_LIGHTING_PERCENT = 3.0
    const val LIMIT_OTHER_PERCENT = 5.0

    data class Input(
        val currentA: Double,
        val lengthM: Double,
        val sectionMm2: Double,
        val voltageV: Double,
        val cosPhi: Double = 0.85,
        val phase: Phase = Phase.THREE,
        val conductor: Conductor = Conductor.CU,
        val reactanceOhmPerM: Double = DEFAULT_REACTANCE_OHM_PER_M,
    )

    data class Result(
        val dropV: Double,
        val dropPercent: Double,
        val receivingEndV: Double,
    )

    fun calculate(input: Input): Result {
        requirePositive("Akım", input.currentA)
        requirePositive("Uzunluk", input.lengthM)
        requirePositive("Kesit", input.sectionMm2)
        requirePositive("Gerilim", input.voltageV)
        requireIn("cosφ", input.cosPhi, 0.0, 1.0)

        val b = if (input.phase == Phase.THREE) 1.0 else 2.0
        val sinPhi = kotlin.math.sqrt(1.0 - input.cosPhi * input.cosPhi)
        val r = input.conductor.rhoOperating * input.lengthM / input.sectionMm2
        val x = input.reactanceOhmPerM * input.lengthM
        val u = b * (r * input.cosPhi + x * sinPhi) * input.currentA
        val u0 = if (input.phase == Phase.THREE) input.voltageV / SQRT3 else input.voltageV
        val percent = 100.0 * u / u0
        // Hat geriliminde gerçek düşüm: trifazede faz düşümü × √3
        val dropLine = if (input.phase == Phase.THREE) u * SQRT3 else u
        return Result(dropV = dropLine, dropPercent = percent, receivingEndV = input.voltageV - dropLine)
    }
}
