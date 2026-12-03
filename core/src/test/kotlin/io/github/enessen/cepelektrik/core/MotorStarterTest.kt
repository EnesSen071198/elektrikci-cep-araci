package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.MotorStarter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MotorStarterTest {

    @Test fun dol_30A() {
        val r = MotorStarter.select(30.0, MotorStarter.Method.DOL)
        assertEquals(32, r.contactors.single().ratingA)
        assertEquals(30.0, r.overloadSettingA!!, 0.0)
        assertEquals(180.0, r.startingCurrentRangeA!!.start, 1e-9)
    }

    @Test fun starDelta_55kW_100A() {
        // In = 100 A → K1/K2 = 57,7 A → 65 A; K3 = 33,3 A → 38 A; termik 57,7 A
        val r = MotorStarter.select(100.0, MotorStarter.Method.STAR_DELTA)
        assertEquals(listOf(65, 65, 38), r.contactors.map { it.ratingA })
        assertEquals(57.74, r.overloadSettingA!!, 0.01)
        assertEquals(200.0, r.startingCurrentRangeA!!.start, 1e-9)
    }

    @Test fun vfd_hasNoSeparateOverload() {
        val r = MotorStarter.select(27.7, MotorStarter.Method.VFD, MotorStarter.Duty.HEAVY)
        assertNull(r.overloadSettingA)
        assertEquals(27.7, r.vfdMinCurrentA!!, 0.0)
    }
}
