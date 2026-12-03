package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.AnalogScaling
import io.github.enessen.cepelektrik.core.calc.AnalogScaling.Range
import io.github.enessen.cepelektrik.core.calc.AnalogScaling.Status
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalogScalingTest {
    private val level = Range(0.0, 5.0) // 0–5 m seviye

    @Test fun linear() {
        assertEquals(2.5, AnalogScaling.mAToValue(12.0, level), 1e-9)
        assertEquals(12.0, AnalogScaling.valueToMa(2.5, level), 1e-9)
        assertEquals(50.0, AnalogScaling.percent(12.0), 1e-9)
        // Negatif aralık: −50…+150 °C, 8 mA → 0 °C
        assertEquals(0.0, AnalogScaling.mAToValue(8.0, Range(-50.0, 150.0)), 1e-9)
    }

    @Test fun squareRoot() {
        // 8 mA → %25 dp → √0,25 = %50 debi
        assertEquals(50.0, AnalogScaling.mAToValue(8.0, Range(0.0, 100.0), squareRoot = true), 1e-9)
        assertEquals(8.0, AnalogScaling.valueToMa(50.0, Range(0.0, 100.0), squareRoot = true), 1e-9)
    }

    @Test fun plcRaw() {
        assertEquals(2.5, AnalogScaling.rawToValue(13824.0, 0.0, 27648.0, level), 1e-9)
        assertEquals(27648.0, AnalogScaling.valueToRaw(5.0, 0.0, 27648.0, level), 1e-9)
    }

    @Test fun namurStatus() {
        assertEquals(Status.FAIL_LOW, AnalogScaling.status(3.5))
        assertEquals(Status.UNDER, AnalogScaling.status(3.7))
        assertEquals(Status.OK, AnalogScaling.status(4.0))
        assertEquals(Status.OVER, AnalogScaling.status(20.8))
        assertEquals(Status.FAIL_HIGH, AnalogScaling.status(21.5))
    }

    @Test fun loopResistance() {
        // 24 V besleme, transmitter min 12 V → 600 Ω
        assertEquals(600.0, AnalogScaling.maxLoopResistance(24.0, 12.0), 1e-9)
    }
}
