package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HistoryScreen() {
    val state = LocalAppState.current
    val entries by state.entries
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            if (entries.isEmpty()) {
                Note("Henüz kayıt yok. Bir hesap sonucundaki kaydet simgesine dokunarak buraya ekleyebilirsin.")
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.sharePdf(entries) }) {
                        Icon(Icons.Outlined.PictureAsPdf, null)
                        Text(tx(" Tümünü PDF paylaş"))
                    }
                    OutlinedButton(onClick = { state.clear() }) { Text(tx("Temizle")) }
                }
            }
        }
        items(entries, key = { it.id }) { e ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${e.tool} · ${AppState.formatDate(e.timestampMs)}", style = MaterialTheme.typography.labelSmall)
                            Text(e.title, style = MaterialTheme.typography.titleSmall)
                        }
                        IconButton(onClick = { state.shareEntry(e) }) { Icon(Icons.Outlined.Share, "Paylaş") }
                        IconButton(onClick = { state.sharePdf(listOf(e)) }) { Icon(Icons.Outlined.PictureAsPdf, "PDF") }
                        IconButton(onClick = { state.delete(e.id) }) { Icon(Icons.Outlined.Delete, "Sil") }
                    }
                    e.lines.forEach {
                        Text(if (it.value.isBlank()) "• ${it.label}" else "• ${it.label}: ${it.value}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
