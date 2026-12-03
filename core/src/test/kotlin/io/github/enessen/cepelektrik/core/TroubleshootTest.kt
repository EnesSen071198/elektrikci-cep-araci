package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.Unbalance
import io.github.enessen.cepelektrik.core.data.OfflineData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TroubleshootTest {

    @Test fun guide_loadsAndEveryCauseHasSourceAndCheck() {
        val g = OfflineData.motorTroubleshoot
        assertTrue(g.symptoms.size >= 6)
        assertEquals(g.symptoms.size, g.symptoms.map { it.id }.toSet().size)
        g.symptoms.flatMap { it.causes }.forEach {
            assertTrue(it.cause, it.source.isNotBlank() && it.checks.isNotEmpty() && it.fix.isNotBlank())
        }
    }

    @Test fun unbalance_nemaExample() {
        // NEMA MG 1 örneği: 460, 467, 450 V → ortalama 459, maks. sapma 9 → %1,96
        assertEquals(1.96, Unbalance.percent(460.0, 467.0, 450.0), 0.01)
        assertEquals(0.0, Unbalance.percent(400.0, 400.0, 400.0), 1e-9)
    }

    @Test fun derating_interpolatesAndRejectsAbove5() {
        assertEquals(1.0, Unbalance.deratingFactor(0.0)!!, 1e-9)
        assertEquals(0.95, Unbalance.deratingFactor(2.0)!!, 1e-9)
        assertEquals(0.75, Unbalance.deratingFactor(5.0)!!, 1e-9)
        assertEquals(0.915, Unbalance.deratingFactor(2.5)!!, 1e-9)
        assertNull(Unbalance.deratingFactor(5.5))
    }
}
