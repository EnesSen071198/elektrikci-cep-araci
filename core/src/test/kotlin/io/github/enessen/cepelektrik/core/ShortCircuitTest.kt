package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.AmpacityTables
import io.github.enessen.cepelektrik.core.calc.Conductor
import io.github.enessen.cepelektrik.core.calc.ProtectionSelector
import io.github.enessen.cepelektrik.core.calc.ShortCircuit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortCircuitTest {

    @Test fun transformer1000kVA_terminals() {
        // EIG Fig. G36: 1000 kVA, uk %6, 410 V → Isc ≈ 23 kA (şebeke 500 MVA dahil ~22,8 kA)
        val r = ShortCircuit.calculate(ShortCircuit.Source(1000.0, 6.0), null)
        assertEquals(22.8, r.iscTransformerKa, 0.3)
        assertTrue(r.assumedTransformerR)
    }

    @Test fun transformer630kVA_withLosses() {
        // 630 kVA, uk %4, Pk 6500 W → Ztr = 10,67 mΩ, Rtr = 2,75 mΩ → Isc ≈ 21,5 kA
        val r = ShortCircuit.calculate(ShortCircuit.Source(630.0, 4.0, copperLossW = 6500.0), null)
        assertEquals(21.5, r.iscTransformerKa, 0.4)
    }

    @Test fun cableReducesIsc() {
        val src = ShortCircuit.Source(1000.0, 6.0)
        val r = ShortCircuit.calculate(src, ShortCircuit.Cable(lengthM = 50.0, sectionMm2 = 95.0, peSectionMm2 = 50.0))
        assertTrue(r.iscEndKa < r.iscTransformerKa)
        // Kablo: R = 0,01851·50/95 = 9,74 mΩ, X = 4 mΩ → toplam ≈ R 12,8 / X 14,1 mΩ → ≈ 12,4 kA
        assertEquals(12.4, r.iscEndKa, 0.4)
        assertTrue(r.minFaultA!! > 0)
    }

    @Test fun conventionalMethod_minFault() {
        // 230 V, 2,5 mm² faz = PE, 30 m: 0,8·230·2,5/(0,0225·2·30) = 340,7 A
        assertEquals(340.7, ShortCircuit.minFaultTn(230.0, 2.5, 2.5, 30.0), 0.5)
        // C16 (Ia = 160 A) için en uzun hat ≈ 63,9 m
        assertEquals(63.9, ShortCircuit.maxLengthTn(230.0, 2.5, 2.5, 160.0), 0.2)
    }

    @Test fun thermalWithstand() {
        assertEquals(115.0, ShortCircuit.kFactor(Conductor.CU, AmpacityTables.Insulation.PVC), 0.0)
        // 10 kA, 0,1 s, k=115 → S ≥ 27,5 mm²
        assertEquals(27.5, ShortCircuit.minSectionThermal(10_000.0, 0.1, 115.0), 0.1)
    }

    @Test fun selector_mcb_and_mccb() {
        val a = ProtectionSelector.select(14.0, 4.5, ProtectionSelector.Load.RESISTIVE, cableIzA = 24.0)
        assertEquals(16, a.ratedA); assertEquals("B", a.curve); assertEquals(6.0, a.minBreakingKa!!, 0.0)
        assertTrue(a.cableOk!!)

        val b = ProtectionSelector.select(140.0, 22.0, ProtectionSelector.Load.GENERAL)
        assertEquals(160, b.ratedA); assertEquals(25.0, b.minBreakingKa!!, 0.0); assertNull(b.curve)

        val c = ProtectionSelector.select(30.0, 30.0, ProtectionSelector.Load.GENERAL, cableIzA = 28.0)
        assertNull(c.minBreakingKa)
        assertFalse(c.cableOk!!)
    }
}
