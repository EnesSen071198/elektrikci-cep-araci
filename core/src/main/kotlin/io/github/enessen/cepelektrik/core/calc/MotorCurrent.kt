package io.github.enessen.cepelektrik.core.calc

/**
 * Motor nominal akımı (rated current).
 *
 * Trifaze: I = P / (√3 · U · η · cosφ)
 * Monofaze: I = P / (U · η · cosφ)
 * P: mil gücü (shaft power, etiketteki kW), U: hat gerilimi (line voltage).
 */
object MotorCurrent {

    data class Input(
        val powerKw: Double,
        val voltageV: Double,
        val cosPhi: Double,
        val efficiency: Double,
        val phase: Phase = Phase.THREE,
    )

    data class Result(
        val ratedCurrentA: Double,
        val inputPowerKw: Double,
        val apparentPowerKva: Double,
        /** Direkt yol vermede (DOL) tipik kalkış akımı aralığı, In × 6…8. */
        val dolStartRangeA: ClosedFloatingPointRange<Double>,
        /** Yıldız-üçgende (star-delta) kalkış akımı ≈ DOL / 3. */
        val starDeltaStartRangeA: ClosedFloatingPointRange<Double>,
    )

    fun calculate(input: Input): Result {
        requirePositive("Güç", input.powerKw)
        requirePositive("Gerilim", input.voltageV)
        requireIn("cosφ", input.cosPhi, 0.1, 1.0)
        requireIn("Verim (η)", input.efficiency, 0.1, 1.0)

        val pInW = input.powerKw * 1000.0 / input.efficiency
        val sVa = pInW / input.cosPhi
        val current = when (input.phase) {
            Phase.THREE -> sVa / (SQRT3 * input.voltageV)
            Phase.SINGLE -> sVa / input.voltageV
        }
        return Result(
            ratedCurrentA = current,
            inputPowerKw = pInW / 1000.0,
            apparentPowerKva = sVa / 1000.0,
            dolStartRangeA = (current * 6.0)..(current * 8.0),
            starDeltaStartRangeA = (current * 2.0)..(current * 8.0 / 3.0),
        )
    }
}
