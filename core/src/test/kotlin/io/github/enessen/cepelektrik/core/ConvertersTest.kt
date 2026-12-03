package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.Converters
import io.github.enessen.cepelektrik.core.calc.Converters.Color.BROWN
import io.github.enessen.cepelektrik.core.calc.Converters.Color.BLACK
import io.github.enessen.cepelektrik.core.calc.Converters.Color.GOLD
import io.github.enessen.cepelektrik.core.calc.Converters.Color.ORANGE
import io.github.enessen.cepelektrik.core.calc.Converters.Color.RED
import io.github.enessen.cepelektrik.core.calc.Converters.Color.VIOLET
import io.github.enessen.cepelektrik.core.calc.Converters.Color.YELLOW
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    @Test fun power() {
        assertEquals(10.06, Converters.kwToHp(7.5), 0.01)
        assertEquals(7.457, Converters.hpToKw(10.0), 0.001)
        assertEquals(20.39, Converters.kwToPs(15.0), 0.01)
    }

    @Test fun temperatureAndPressure() {
        assertEquals(212.0, Converters.cToF(100.0), 1e-9)
        assertEquals(40.0, Converters.fToC(104.0), 1e-9)
        assertEquals(145.04, Converters.barToPsi(10.0), 0.01)
    }

    @Test fun awg() {
        assertEquals(5.261, Converters.awgAreaMm2(10), 0.005)
        assertEquals(3.309, Converters.awgAreaMm2(12), 0.005)
        assertEquals(107.2, Converters.awgAreaMm2(-3), 0.1) // 4/0
        assertEquals(12, Converters.mm2ToNearestAwg(3.3))
        assertEquals(6.0, Converters.iecEquivalentAtLeast(Converters.awgAreaMm2(10))!!, 0.0)
        assertEquals("0000 (4/0) AWG", Converters.awgLabel(-3))
    }

    @Test fun resistorDecode() {
        val r = Converters.decodeResistor(listOf(YELLOW, VIOLET), RED, GOLD)
        assertEquals(4700.0, r.ohms, 1e-9)
        assertEquals(5.0, r.tolerancePercent!!, 0.0)
        // 5 bant: kahverengi siyah siyah kırmızı kahverengi = 10 kΩ %1
        assertEquals(10_000.0, Converters.decodeResistor(listOf(BROWN, BLACK, BLACK), RED, BROWN).ohms, 1e-9)
        assertEquals("4.7 kΩ", Converters.formatOhms(4700.0))
    }

    @Test fun resistorEncode() {
        assertEquals(listOf(YELLOW, VIOLET, RED), Converters.encodeResistor4(4700.0))
        assertEquals(listOf(BROWN, BLACK, ORANGE), Converters.encodeResistor4(10_000.0))
        assertEquals(listOf(BROWN, BLACK, GOLD), Converters.encodeResistor4(1.0))
    }
}
