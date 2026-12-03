package io.github.enessen.cepelektrik.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

@Composable
fun SettingsScreen() = ScreenColumn {
    val state = LocalAppState.current
    val theme by state.theme
    val lang by state.lang
    ChoiceRow("Tema", AppState.ThemeMode.entries, theme, {
        when (it) { AppState.ThemeMode.SYSTEM -> "Sistem"; AppState.ThemeMode.LIGHT -> "Açık"; AppState.ThemeMode.DARK -> "Koyu" }
    }) { state.setTheme(it) }
    ChoiceRow("Dil", Lang.entries, lang, { if (it == Lang.TR) "Türkçe" else "English" }) { state.setLang(it) }
    if (lang == Lang.EN) {
        Note("English covers menus, labels and calculations. ABB fault descriptions and SAP PM steps are in Turkish.")
    }
    HorizontalDivider()
    Text(tx("Hakkında"), style = MaterialTheme.typography.titleMedium)
    Note(DISCLAIMER, warning = true)
    Note(
        "Elektrikçi Cep, saha elektrik / otomasyon mühendisleri için offline ön boyutlandırma ve hızlı başvuru aracıdır. " +
            "İnternet izni yoktur, veri toplamaz. Hesaplar proje onayı, ölçüm ve yetkili mühendis kararı yerine geçmez.",
    )
}
