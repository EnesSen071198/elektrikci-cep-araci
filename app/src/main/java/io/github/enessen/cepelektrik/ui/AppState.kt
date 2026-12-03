package io.github.enessen.cepelektrik.ui

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.FileProvider
import io.github.enessen.cepelektrik.core.data.HistoryEntry
import io.github.enessen.cepelektrik.core.data.HistoryStore
import io.github.enessen.cepelektrik.core.data.KeySetStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Uygulama genelindeki yerel (offline) durum: hesap geçmişi ve favoriler. */
class AppState(private val context: Context) {
    private val history = HistoryStore(File(context.filesDir, "history.json"))
    private val favStore = KeySetStore(File(context.filesDir, "favorites.txt"))

    private val prefs = context.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    enum class ThemeMode { SYSTEM, LIGHT, DARK }

    val theme = mutableStateOf(
        runCatching { ThemeMode.valueOf(prefs.getString("tema", null) ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
    )
    val lang = mutableStateOf(runCatching { Lang.valueOf(prefs.getString("dil", null) ?: "TR") }.getOrDefault(Lang.TR))

    val disclaimerAccepted = mutableStateOf(prefs.getBoolean("sorumluluk_kabul", false))
    fun acceptDisclaimer() { disclaimerAccepted.value = true; prefs.edit().putBoolean("sorumluluk_kabul", true).apply() }

    fun setTheme(t: ThemeMode) { theme.value = t; prefs.edit().putString("tema", t.name).apply() }
    fun setLang(l: Lang) { lang.value = l; prefs.edit().putString("dil", l.name).apply() }

    val entries = mutableStateOf(history.load())
    val favorites = mutableStateOf(favStore.load())

    fun save(tool: String, title: String, lines: List<Pair<String, String>>) {
        history.add(tool, title, lines)
        entries.value = history.load()
    }

    fun delete(id: Long) { history.delete(id); entries.value = history.load() }
    fun clear() { history.clear(); entries.value = emptyList() }
    fun toggleFavorite(key: String) { favorites.value = favStore.toggle(key) }

    fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "Paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun shareEntry(e: HistoryEntry) = shareText(HistoryStore.toText(e, formatDate(e.timestampMs)))

    /** Seçilen kayıtları A4 PDF'e yazar ve paylaşım menüsünü açar. */
    fun sharePdf(list: List<HistoryEntry>) {
        val file = File(File(context.cacheDir, "pdf").apply { mkdirs() }, "elektrikci-cep-hesaplar.pdf")
        writePdf(list, file)
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "PDF paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun writePdf(list: List<HistoryEntry>, out: File) {
        val doc = PdfDocument()
        val w = 595; val h = 842; val margin = 40f; val lh = 15f
        val body = Paint().apply { textSize = 10.5f; isAntiAlias = true }
        val bold = Paint(body).apply { typeface = Typeface.DEFAULT_BOLD; textSize = 12f }
        val small = Paint(body).apply { textSize = 8.5f; color = 0xFF555555.toInt() }

        var pageNo = 0
        var page: PdfDocument.Page? = null
        var y = 0f
        fun newPage() {
            page?.let { doc.finishPage(it) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(w, h, pageNo).create())
            y = margin
            page!!.canvas.drawText("Elektrikçi Cep · Hesap raporu · ${formatDate(System.currentTimeMillis())}", margin, y, small)
            y += lh * 1.5f
        }
        fun line(text: String, p: Paint) {
            if (page == null || y > h - margin - lh) newPage()
            page!!.canvas.drawText(text.take(110), margin, y, p)
            y += lh
        }
        newPage()
        list.forEach { e ->
            line("${e.tool} · ${formatDate(e.timestampMs)}", small)
            line(e.title, bold)
            e.lines.forEach { line(if (it.value.isBlank()) "• ${it.label}" else "• ${it.label}: ${it.value}", body) }
            y += lh / 2
        }
        line("Bu rapor ön boyutlandırma içindir; ölçüm ve yetkili mühendis onayı yerine geçmez.", small)
        page?.let { doc.finishPage(it) }
        out.outputStream().use { doc.writeTo(it) }
        doc.close()
    }

    companion object {
        fun formatDate(ms: Long): String = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(ms))
    }
}

val LocalAppState = staticCompositionLocalOf<AppState> { error("AppState sağlanmadı") }

/** Şu an açık aracın adı; ResultCard kaydederken kullanır. */
val LocalToolTitle = staticCompositionLocalOf { "" }
