package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.data.ReferenceTables
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenceTablesTest {
    @Test fun ip54() {
        val r = ReferenceTables.explainIp("ip 54")
        assertTrue(r[0].contains("Toza karşı"))
        assertTrue(r[1].contains("sıçrayan"))
    }

    @Test fun ipx5() {
        assertTrue(ReferenceTables.explainIp("IPX5")[0].contains("belirtilmemiş"))
    }

    @Test(expected = IllegalArgumentException::class) fun invalid() {
        ReferenceTables.explainIp("IP79")
    }

    @Test fun ikHas11Levels() {
        assertEquals(11, ReferenceTables.IK.rows.size)
    }
}
