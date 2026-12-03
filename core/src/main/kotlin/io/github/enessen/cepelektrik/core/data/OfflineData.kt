package io.github.enessen.cepelektrik.core.data

import kotlinx.serialization.json.Json

/**
 * Uygulamaya gömülü (offline) veri. JSON dosyaları core modülünün kaynaklarında durur
 * ve APK'nın içine paketlenir; ağ bağlantısı gerekmez.
 */
object OfflineData {

    private val json = Json { ignoreUnknownKeys = true }

    private fun read(path: String): String =
        requireNotNull(OfflineData::class.java.getResourceAsStream(path)) { "Kaynak bulunamadı: $path" }
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

    val faultCodes: FaultCodeBook by lazy { json.decodeFromString(read("/data/abb_fault_codes.json")) }

    val sapPm: SapCheatSheet by lazy { json.decodeFromString(read("/data/sap_pm.json")) }

    val checklists: ChecklistBook by lazy { json.decodeFromString(read("/data/checklists.json")) }

    val motorTroubleshoot: TroubleGuide by lazy { json.decodeFromString(read("/data/motor_troubleshoot.json")) }

    /** Kod, isim veya açıklamada arar; büyük/küçük harf ve Türkçe karakter duyarsız. */
    fun searchFaults(query: String, drive: String? = null): List<FaultCode> {
        val q = query.trim().normalize()
        return faultCodes.entries.filter { e ->
            (drive == null || e.drive == drive) &&
                (q.isEmpty() || listOf(e.code, e.name, e.nameTr, e.cause).any { it.normalize().contains(q) })
        }
    }

    private fun String.normalize(): String = lowercase()
        .replace('ı', 'i').replace('İ', 'i').replace('ş', 's').replace('ğ', 'g')
        .replace('ü', 'u').replace('ö', 'o').replace('ç', 'c').replace("\u0307", "")
}
