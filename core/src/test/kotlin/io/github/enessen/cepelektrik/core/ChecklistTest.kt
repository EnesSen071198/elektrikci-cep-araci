package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.data.OfflineData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChecklistTest {
    @Test fun checklists_loadWithSources() {
        val lists = OfflineData.checklists.lists
        assertTrue(lists.size >= 4)
        assertEquals(lists.size, lists.map { it.id }.toSet().size)
        lists.forEach { assertTrue(it.id, it.source.isNotBlank() && it.items.size >= 5) }
        assertEquals(5, lists.first { it.id == "bes-kural" }.items.size)
    }
}
