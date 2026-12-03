package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.IconButton
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.data.FaultCode
import io.github.enessen.cepelektrik.core.data.OfflineData
import io.github.enessen.cepelektrik.core.data.SapTransaction

@Composable
fun FaultCodeScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var drive by rememberSaveable { mutableStateOf<String?>(null) }
    var onlyFav by rememberSaveable { mutableStateOf(false) }
    val state = LocalAppState.current
    val favs by state.favorites
    val results = remember(query, drive, onlyFav, favs) {
        OfflineData.searchFaults(query, drive).filter { !onlyFav || "${it.drive}:${it.code}" in favs }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                label = { Text(tx("Kod veya kelime (ör. 2330, toprak, fan)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf(null, "ACS580", "ACS880").forEach { d ->
                    FilterChip(selected = drive == d, onClick = { drive = d }, label = { Text(d ?: "Tümü") })
                }
                FilterChip(
                    selected = onlyFav,
                    onClick = { onlyFav = !onlyFav },
                    label = { Text("★ Favoriler (${favs.size})") },
                )
            }
            Note(
                "Girişler ABB firmware kılavuzlarının Fault tracing bölümünden özetlendi. " +
                    "\"Doğrulanmadı\" etiketli kayıtları sürücünün kendi kılavuzuyla karşılaştır; yazılım sürümüne göre fark olabilir.",
                warning = true,
            )
        }
        items(results, key = { it.drive + it.code }) { f ->
            val key = "${f.drive}:${f.code}"
            FaultCard(f, key in favs) { state.toggleFavorite(key) }
        }
        if (results.isEmpty()) item { Text(tx("Sonuç yok. Listede olmayan kodu uydurma yerine kılavuzdan kontrol et.")) }
    }
}

@Composable
private fun FaultCard(f: FaultCode, favorite: Boolean, onToggleFavorite: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(f.code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Column(Modifier.weight(1f)) {
                    Text(f.nameTr, style = MaterialTheme.typography.titleSmall)
                    Text("${f.name} · ${f.drive}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (favorite) "Favoriden çıkar" else "Favorilere ekle",
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Text("Neden: ${f.cause}", style = MaterialTheme.typography.bodyMedium)
            Text("Yapılacak: ${f.action}", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(if (f.verified) "Doğrulandı" else "Doğrulanmadı") })
                Text(f.source, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun SapScreen() {
    val sheet = remember { OfflineData.sapPm }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { Note(sheet.note) }
        items(sheet.transactions, key = { it.code }) { SapCard(it) }
    }
}

@Composable
private fun SapCard(t: SapTransaction) {
    var open by rememberSaveable(t.code) { mutableStateOf(false) }
    Card(onClick = { open = !open }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text("${t.title} (${t.titleEn})", style = MaterialTheme.typography.titleSmall)
            Text(t.whenToUse, style = MaterialTheme.typography.bodyMedium)
            if (open) {
                t.steps.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodyMedium) }
                t.tips.forEach { Text("İpucu: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary) }
                t.pitfalls.forEach { Text("⚠ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                if (t.related.isNotEmpty()) Text("İlgili: ${t.related.joinToString()}", style = MaterialTheme.typography.labelSmall)
            } else {
                Text(tx("Adımlar için dokun"), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
