package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.Insulation
import org.junit.Assert.assertEquals
import org.junit.Test

class InsulationTest {
    @Test fun ratios() {
        assertEquals(2.5, Insulation.pi(200.0, 500.0), 1e-9)
        assertEquals(1.5, Insulation.dar(100.0, 150.0), 1e-9)
    }

    @Test fun temperatureCorrection_halvesPer10C() {
        assertEquals(100.0, Insulation.correctTo40(100.0, 40.0), 1e-9)
        assertEquals(25.0, Insulation.correctTo40(100.0, 20.0), 1e-9)
        assertEquals(200.0, Insulation.correctTo40(100.0, 50.0), 1e-9)
    }

    @Test fun ieee43Tables() {
        assertEquals(500..500, Insulation.testVoltage(400.0))
        assertEquals(1000..2500, Insulation.testVoltage(3300.0))
        assertEquals(2500..5000, Insulation.testVoltage(6300.0))
        assertEquals(5.0, Insulation.minimumMOhm(Insulation.Winding.RANDOM_LV, 0.4), 1e-9)
        assertEquals(7.6, Insulation.minimumMOhm(Insulation.Winding.OLD, 6.6), 1e-9)
        assertEquals(2.0, Insulation.minimumPi(classA = false), 1e-9)
    }
}
