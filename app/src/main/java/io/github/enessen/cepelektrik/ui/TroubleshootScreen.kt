package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.calc.References
import io.github.enessen.cepelektrik.core.calc.Unbalance
import io.github.enessen.cepelektrik.core.data.Cause
import io.github.enessen.cepelektrik.core.data.OfflineData

@Composable
fun TroubleshootScreen() = ScreenColumn {
    val guide = remember { OfflineData.motorTroubleshoot }
    val en = LocalLang.current == Lang.EN
    var selected by rememberSaveable { mutableStateOf(guide.symptoms.first().id) }

    Text(tx("Belirti seç"), style = MaterialTheme.typography.titleMedium)
    ChoiceRow("", guide.symptoms.map { it.id }, selected, { id ->
        guide.symptoms.first { it.id == id }.let { if (en) it.titleEn else it.title }
    }) { selected = it }
    Note(guide.note, warning = true)
    guide.symptoms.first { it.id == selected }.causes.forEachIndexed { i, c -> CauseCard(i + 1, c) }

    HorizontalDivider()
    Text(tx("Gerilim dengesizliği"), style = MaterialTheme.typography.titleMedium)
    val u1 = rememberField("400"); val u2 = rememberField("395"); val u3 = rememberField("408")
    NumberField("U12", u1, "V"); NumberField("U23", u2, "V"); NumberField("U31", u3, "V")
    safeCalc { Unbalance.percent(u1.value.toNum()!!, u2.value.toNum()!!, u3.value.toNum()!!) }
        .onSuccess { p ->
            val k = Unbalance.deratingFactor(p)
            ResultCard(
                "%${p.fmt(2)}",
                listOf(
                    "Güç düşürme katsayısı" to (k?.fmt(2) ?: "—"),
                    "Değerlendirme" to when {
                        p <= 1.0 -> "Uygun (≤ %1)"
                        k != null -> "Motor gücü düşürülmeli"
                        else -> "%5 üstü: çalıştırma önerilmez"
                    },
                ),
            )
        }
        .onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    FormulaCard(References.UNBALANCE)
    Text(tx("Kaynaklar"), style = MaterialTheme.typography.labelLarge)
    guide.sources.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
}

@Composable
private fun CauseCard(n: Int, c: Cause) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$n. ${c.cause}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            c.checks.forEach { Text("☐ $it", style = MaterialTheme.typography.bodyMedium) }
            Text("${tx("Çözüm")}: ${c.fix}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text("${tx("Kaynak")}: ${c.source}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
