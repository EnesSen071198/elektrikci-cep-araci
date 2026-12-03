package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.data.OfflineData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DriveParamTest {
    @Test fun params_wellFormedAndUnique() {
        val g = OfflineData.driveParams
        assertFalse("doğrulanmadan true yapılmamalı", g.verified)
        val all = g.steps.flatMap { it.params }
        assertTrue(all.size >= 40)
        val id = Regex("^\\d{2}\\.\\d{2}$")
        all.forEach { assertTrue(it.id, id.matches(it.id) && it.drives.isNotEmpty()) }
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun search_findsByNumberAndTurkishName() {
        assertEquals("99.06", OfflineData.searchParams("99.06").single().params.single().id)
        assertTrue(OfflineData.searchParams("HIZLANMA").flatMap { it.params }.any { it.id == "23.12" })
    }
}
