package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.data.HistoryStore
import io.github.enessen.cepelektrik.core.data.KeySetStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HistoryTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun addLoadDeleteAndLimit() {
        val store = HistoryStore(tmp.root.resolve("h/history.json"), maxEntries = 3)
        assertTrue(store.load().isEmpty())
        val a = store.add("Motor", "In ≈ 27,7 A", listOf("Güç" to "15 kW"), now = 1000)
        store.add("Kablo", "4 mm²", emptyList(), now = 1000) // aynı an: id yine benzersiz
        store.add("Kablo", "6 mm²", emptyList(), now = 3000)
        store.add("Kablo", "10 mm²", emptyList(), now = 4000)
        val list = store.load()
        assertEquals(3, list.size)
        assertEquals("10 mm²", list.first().title)
        assertEquals(list.size, list.map { it.id }.toSet().size)
        store.delete(list.first().id)
        assertEquals(2, store.load().size)
        assertTrue(store.load().none { it.id == a.id })
    }

    @Test fun textExport() {
        val store = HistoryStore(tmp.root.resolve("history.json"))
        val e = store.add("Motor", "In ≈ 27,7 A", listOf("Güç" to "15 kW"), now = 0)
        val t = HistoryStore.toText(e, "03.12.2026")
        assertTrue(t.contains("• Güç: 15 kW"))
    }

    @Test fun corruptFileIsIgnored() {
        val f = tmp.root.resolve("history.json").apply { writeText("{bozuk") }
        assertTrue(HistoryStore(f).load().isEmpty())
    }

    @Test fun favorites() {
        val s = KeySetStore(tmp.root.resolve("fav.txt"))
        assertEquals(setOf("ACS580:2310"), s.toggle("ACS580:2310"))
        assertEquals(emptySet<String>(), s.toggle("ACS580:2310"))
    }
}
