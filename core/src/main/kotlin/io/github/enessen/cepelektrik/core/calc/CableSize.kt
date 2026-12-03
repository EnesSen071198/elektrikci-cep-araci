package io.github.enessen.cepelektrik.core.calc

import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Insulation
import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Loaded
import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Method

/**
 * Kablo kesiti seçimi (cable sizing), bakır iletken, AG.
 *
 * 1. Isıl kriter (thermal): Ib ≤ In ≤ Iz,  Iz = I_tablo · k_sıcaklık · k_grup
 * 2. Gerilim düşümü kriteri: Δu% ≤ sınır
 * Sonuç = iki kriterden büyük olan kesit.
 *
 * Not: Kısa devre ısıl dayanımı (k²S² ≥ I²t) ve hata çevrim empedansı bu modülde yok;
 * topraklama/koruma modülünde ayrıca kontrol edilir.
 */
object CableSize {

    data class Input(
        val designCurrentA: Double,
        /** Koruma cihazı anma akımı In. Boşsa Ib kullanılır. */
        val protectiveDeviceA: Double? = null,
        val lengthM: Double,
        val voltageV: Double = 400.0,
        val phase: Phase = Phase.THREE,
        val cosPhi: Double = 0.85,
        val method: Method = Method.C,
        val insulation: Insulation = Insulation.PVC,
        val ambientC: Int = 30,
        val groupedCircuits: Int = 1,
        val maxDropPercent: Double = VoltageDrop.LIMIT_OTHER_PERCENT,
    )

    enum class Governing { THERMAL, VOLTAGE_DROP }

    data class Result(
        val sectionMm2: Double,
        val thermalSectionMm2: Double,
        val governing: Governing,
        val tableCapacityA: Double,
        val correctedCapacityA: Double,
        val temperatureFactor: Double,
        val groupingFactor: Double,
        val dropPercent: Double,
        val tablesVerified: Boolean = AmpacityTables.VERIFIED,
    )

    fun calculate(input: Input): Result {
        requirePositive("Tasarım akımı Ib", input.designCurrentA)
        requirePositive("Uzunluk", input.lengthM)
        val inA = input.protectiveDeviceA ?: input.designCurrentA
        require(inA >= input.designCurrentA) { "Koruma anma akımı In, Ib'den küçük olamaz (Ib ≤ In ≤ Iz)" }

        val loaded = if (input.phase == Phase.THREE) Loaded.THREE else Loaded.TWO
        val caps = AmpacityTables.capacities(input.method, input.insulation, loaded)
        val kT = AmpacityTables.temperatureFactor(input.insulation, input.ambientC)
        val kG = AmpacityTables.groupingFactor(input.groupedCircuits)
        val k = kT * kG
        val sections = AmpacityTables.SECTIONS_MM2

        val thermalIdx = caps.indexOfFirst { it * k >= inA }
        require(thermalIdx >= 0) {
            "Akım çok yüksek: ${sections.last()} mm² tek kablo yetmiyor, paralel kablo gerekir"
        }

        fun drop(idx: Int) = VoltageDrop.calculate(
            VoltageDrop.Input(
                currentA = input.designCurrentA,
                lengthM = input.lengthM,
                sectionMm2 = sections[idx],
                voltageV = input.voltageV,
                cosPhi = input.cosPhi,
                phase = input.phase,
            ),
        ).dropPercent

        var idx = thermalIdx
        while (idx < sections.lastIndex && drop(idx) > input.maxDropPercent) idx++
        require(drop(idx) <= input.maxDropPercent) {
            "Gerilim düşümü ${sections.last()} mm²'de bile %${"%.1f".format(input.maxDropPercent)} sınırını aşıyor"
        }

        return Result(
            sectionMm2 = sections[idx],
            thermalSectionMm2 = sections[thermalIdx],
            governing = if (idx == thermalIdx) Governing.THERMAL else Governing.VOLTAGE_DROP,
            tableCapacityA = caps[idx],
            correctedCapacityA = caps[idx] * k,
            temperatureFactor = kT,
            groupingFactor = kG,
            dropPercent = drop(idx),
        )
    }
}
