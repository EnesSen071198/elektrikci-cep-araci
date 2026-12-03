package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.data.OfflineData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineDataTest {

    @Test fun faultCodes_loadAndAreWellFormed() {
        val entries = OfflineData.faultCodes.entries
        assertTrue(entries.size >= 80)
        val hex = Regex("^[0-9A-F]{4}$")
        entries.forEach {
            assertTrue("kod: ${it.code}", hex.matches(it.code))
            assertTrue("kaynak boş: ${it.code}", it.source.isNotBlank())
            assertTrue(it.drive == "ACS580" || it.drive == "ACS880")
        }
        // Aynı sürücüde aynı kod iki kez olmamalı
        assertEquals(entries.size, entries.map { it.drive to it.code }.toSet().size)
    }

    @Test fun search_isTurkishInsensitive() {
        assertTrue(OfflineData.searchFaults("TOPRAK").any { it.code == "2330" })
        assertTrue(OfflineData.searchFaults("ısı").isNotEmpty() || OfflineData.searchFaults("sicaklik").isNotEmpty())
        assertEquals(1, OfflineData.searchFaults("2310", drive = "ACS880").size)
    }

    @Test fun sap_containsRequestedTransactions() {
        val codes = OfflineData.sapPm.transactions.joinToString(" ") { it.code }
        listOf("IW21", "IE02", "IE4N", "IW31", "IW32", "MM01", "CV01N", "CV02N").forEach {
            assertTrue("eksik: $it", codes.contains(it))
        }
    }
}
