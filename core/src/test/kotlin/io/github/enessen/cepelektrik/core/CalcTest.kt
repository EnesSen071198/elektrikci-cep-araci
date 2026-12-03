package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.AmpacityTables
import io.github.enessen.cepelektrik.core.calc.CableSize
import io.github.enessen.cepelektrik.core.calc.Compensation
import io.github.enessen.cepelektrik.core.calc.Earthing
import io.github.enessen.cepelektrik.core.calc.MotorCurrent
import io.github.enessen.cepelektrik.core.calc.Phase
import io.github.enessen.cepelektrik.core.calc.VoltageDrop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcTest {

    @Test fun motor_15kW_400V() {
        // 15 kW, 400 V, cosφ 0.85, η 0.92 → I = 15000 / (√3·400·0.92·0.85) ≈ 27.7 A
        val r = MotorCurrent.calculate(MotorCurrent.Input(15.0, 400.0, 0.85, 0.92))
        assertEquals(27.69, r.ratedCurrentA, 0.05)
        assertEquals(r.ratedCurrentA * 6, r.dolStartRangeA.start, 1e-9)
    }

    @Test fun motor_singlePhase() {
        // 2.2 kW, 230 V, cosφ 0.9, η 0.85 → 2200/(230·0.85·0.9) ≈ 12.5 A
        val r = MotorCurrent.calculate(MotorCurrent.Input(2.2, 230.0, 0.9, 0.85, Phase.SINGLE))
        assertEquals(12.50, r.ratedCurrentA, 0.02)
    }

    @Test fun voltageDrop_threePhase_handCalc() {
        // 50 A, 100 m, 16 mm² Cu, cosφ 0.85, 400 V
        // R = 0.0225·100/16 = 0.140625 Ω; X = 0.008 Ω; sinφ = 0.5268
        // u = (0.140625·0.85 + 0.008·0.5268)·50 = 6.188 V (faz) → %2.68
        val r = VoltageDrop.calculate(VoltageDrop.Input(50.0, 100.0, 16.0, 400.0, 0.85))
        assertEquals(2.68, r.dropPercent, 0.01)
        assertEquals(10.72, r.dropV, 0.02)
    }

    @Test fun voltageDrop_singlePhase_usesTwoConductors() {
        // 16 A, 30 m, 2.5 mm² Cu, cosφ 1, 230 V → u = 2·0.0225·30/2.5·16 = 8.64 V → %3.76
        val r = VoltageDrop.calculate(VoltageDrop.Input(16.0, 30.0, 2.5, 230.0, 1.0, Phase.SINGLE))
        assertEquals(8.64, r.dropV, 0.01)
        assertEquals(3.757, r.dropPercent, 0.01)
    }

    @Test fun cable_thermalGoverns_shortRun() {
        // 30 A, yöntem C PVC 3 yüklü, 30 °C, tek devre → 4 mm² (32 A ≥ 30 A)
        val r = CableSize.calculate(CableSize.Input(designCurrentA = 30.0, lengthM = 10.0))
        assertEquals(4.0, r.sectionMm2, 0.0)
        assertEquals(CableSize.Governing.THERMAL, r.governing)
    }

    @Test fun cable_groupingAndTemperature() {
        // 30 A, 40 °C (0.87), 3 devre (0.70) → k = 0.609 → gereken tablo ≥ 49.3 A → 10 mm² (57 A)
        val r = CableSize.calculate(
            CableSize.Input(designCurrentA = 30.0, lengthM = 10.0, ambientC = 40, groupedCircuits = 3),
        )
        assertEquals(10.0, r.sectionMm2, 0.0)
        assertEquals(0.87, r.temperatureFactor, 0.0)
        assertEquals(0.70, r.groupingFactor, 0.0)
    }

    @Test fun cable_voltageDropGoverns_longRun() {
        val r = CableSize.calculate(CableSize.Input(designCurrentA = 30.0, lengthM = 300.0, maxDropPercent = 5.0))
        assertEquals(CableSize.Governing.VOLTAGE_DROP, r.governing)
        assertTrue(r.dropPercent <= 5.0)
        assertTrue(r.sectionMm2 > r.thermalSectionMm2)
    }

    @Test fun ampacity_tablesAreMonotonic() {
        for (m in AmpacityTables.Method.entries) for (i in AmpacityTables.Insulation.entries)
            for (l in AmpacityTables.Loaded.entries) {
                val c = AmpacityTables.capacities(m, i, l)
                assertEquals(AmpacityTables.SECTIONS_MM2.size, c.size)
                for (k in 1 until c.size) assertTrue("$m $i $l", c[k] > c[k - 1])
            }
    }

    @Test fun compensation_100kW_075_to_098() {
        // tan(acos 0.75) = 0.8819, tan(acos 0.98) = 0.2031 → Qc = 67.9 kVAr
        val r = Compensation.calculate(Compensation.Input(100.0, 0.75, 0.98))
        assertEquals(67.88, r.requiredKvar, 0.05)
        // Üçgen: C = 67880/(3·314.16·400²) = 450 µF
        assertEquals(450.1, r.capacitancePerPhaseUf, 0.5)
        assertEquals(98.0, r.capacitorLineCurrentA, 0.1)
    }

    @Test fun compensation_meterRatio() {
        val r = Compensation.fromMeter(10_000.0, 2_500.0)
        assertEquals(25.0, r.ratioPercent, 1e-9)
        assertTrue(r.overLimit)
        assertEquals(0.970, r.averageCosPhi, 0.001)
        assertFalse(Compensation.fromMeter(10_000.0, 1_500.0).overLimit)
    }

    @Test fun earthing_rod() {
        // ρ=100 Ω·m, L=3 m, d=16 mm: 100/(2π·3)·(ln(1500)−1) = 5.305·6.313 ≈ 33.5 Ω
        assertEquals(33.5, Earthing.rodResistance(100.0, 3.0, 16.0), 0.1)
    }

    @Test fun earthing_tt_and_tn() {
        assertEquals(1666.7, Earthing.ttMaxEarthResistance(30.0), 0.1)
        val tn = Earthing.tnLoopCheck(230.0, 16.0, Earthing.McbCurve.B, measuredZsOhm = 2.5)
        assertEquals(80.0, tn.tripCurrentA, 0.0)
        assertEquals(2.875, tn.maxLoopImpedanceOhm, 1e-9)
        assertTrue(tn.ok!!)
    }
}
