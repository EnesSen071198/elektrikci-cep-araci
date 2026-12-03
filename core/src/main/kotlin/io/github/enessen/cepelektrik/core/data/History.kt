package io.github.enessen.cepelektrik.core.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class HistoryLine(val label: String, val value: String)

@Serializable
data class HistoryEntry(
    val id: Long,
    val tool: String,
    val title: String,
    val lines: List<HistoryLine>,
    val timestampMs: Long,
)

/**
 * Hesap geçmişi: cihazda tek bir JSON dosyasında tutulur (offline, buluta gitmez).
 * En yeni kayıt başta, en fazla [maxEntries] kayıt.
 */
class HistoryStore(private val file: File, private val maxEntries: Int = 200) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    fun load(): List<HistoryEntry> = runCatching {
        if (!file.exists()) emptyList() else json.decodeFromString<List<HistoryEntry>>(file.readText(Charsets.UTF_8))
    }.getOrDefault(emptyList())

    fun add(tool: String, title: String, lines: List<Pair<String, String>>, now: Long = System.currentTimeMillis()): HistoryEntry {
        val current = load()
        val entry = HistoryEntry(
            id = maxOf(now, (current.maxOfOrNull { it.id } ?: 0L) + 1),
            tool = tool,
            title = title,
            lines = lines.map { HistoryLine(it.first, it.second) },
            timestampMs = now,
        )
        save((listOf(entry) + current).take(maxEntries))
        return entry
    }

    fun delete(id: Long) = save(load().filterNot { it.id == id })

    fun clear() = save(emptyList())

    private fun save(list: List<HistoryEntry>) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.encodeToString(list), Charsets.UTF_8)
        if (!tmp.renameTo(file)) { file.writeText(tmp.readText()); tmp.delete() }
    }

    companion object {
        /** Paylaşım için düz metin. */
        fun toText(e: HistoryEntry, date: String): String = buildString {
            appendLine("${e.tool} · $date")
            appendLine(e.title)
            e.lines.forEach { appendLine(if (it.value.isBlank()) "• ${it.label}" else "• ${it.label}: ${it.value}") }
            append("— Elektrikçi Cep (ön boyutlandırma; mühendislik onayı yerine geçmez)")
        }
    }
}

/** Favori arıza kodları gibi basit anahtar kümeleri için dosya tabanlı küme. */
class KeySetStore(private val file: File) {
    fun load(): Set<String> = runCatching {
        if (!file.exists()) emptySet() else file.readLines(Charsets.UTF_8).filter { it.isNotBlank() }.toSet()
    }.getOrDefault(emptySet())

    fun toggle(key: String): Set<String> {
        val s = load().toMutableSet()
        if (!s.add(key)) s.remove(key)
        file.parentFile?.mkdirs()
        file.writeText(s.sorted().joinToString("\n"), Charsets.UTF_8)
        return s
    }
}
