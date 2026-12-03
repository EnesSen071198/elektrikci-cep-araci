package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.Transformer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransformerTest {
    @Test fun selection() {
        val s = Transformer.select(500.0, 0.8, 0.9, 20.0)
        assertEquals(444.44, s.loadKva, 0.01)
        assertEquals(533.33, s.requiredKva, 0.01)
        assertEquals(630, s.selectedKva)
        assertEquals(70.55, s.loadingPercent!!, 0.01)
        assertNull(Transformer.select(5000.0, 1.0, 0.9, 0.0).selectedKva)
    }

    @Test fun currents() {
        assertEquals(909.3, Transformer.ratedCurrent(630.0, 400.0), 0.1)
        assertEquals(22.73, Transformer.secondaryIsc(630.0, 400.0, 4.0) / 1000, 0.01)
        assertEquals(4.0, Transformer.minUk(630.0), 1e-9)
        assertEquals(6.0, Transformer.minUk(1600.0), 1e-9)
    }
}
