package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.data.HistoryEntry
import io.github.enessen.cepelektrik.core.data.HistoryLine
import io.github.enessen.cepelektrik.core.data.OfflineData

@Composable
fun ChecklistScreen() = ScreenColumn {
    val book = remember { OfflineData.checklists }
    val en = LocalLang.current == Lang.EN
    val state = LocalAppState.current
    val tool = LocalToolTitle.current
    var listId by rememberSaveable { mutableStateOf(book.lists.first().id) }
    val list = book.lists.first { it.id == listId }
    // Liste başına işaretler: "id:index" anahtarları
    var checked by rememberSaveable { mutableStateOf(setOf<String>()) }
    val equipment = rememberField("")
    val person = rememberField("")

    ChoiceRow("Liste", book.lists.map { it.id }, listId, { id -> book.lists.first { it.id == id }.let { if (en) it.titleEn else it.title } }) {
        listId = it
    }
    if (list.note.isNotBlank()) Note(list.note, warning = true)

    val done = list.items.indices.count { "${list.id}:$it" in checked }
    Text("${tx("İlerleme")}: $done / ${list.items.size}", style = MaterialTheme.typography.labelLarge)
    LinearProgressIndicator(progress = { done.toFloat() / list.items.size }, modifier = Modifier.fillMaxWidth())

    list.items.forEachIndexed { i, item ->
        val key = "${list.id}:$i"
        val on = key in checked
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth().toggleable(
                value = on,
                role = Role.Checkbox,
                onValueChange = { checked = if (it) checked + key else checked - key },
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 12.dp, top = 4.dp, bottom = 4.dp)) {
                Checkbox(checked = on, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                Text("${i + 1}. $item", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    OutlinedTextField(equipment.value, { equipment.value = it }, label = { Text(tx("Ekipman / pano no")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(person.value, { person.value = it }, label = { Text(tx("Kontrol eden")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { checked = checked.filterNot { it.startsWith("${list.id}:") }.toSet() }) {
            Icon(Icons.Outlined.RestartAlt, null); Text(" ${tx("Sıfırla")}")
        }
        OutlinedButton(onClick = {
            val lines = buildList {
                if (equipment.value.isNotBlank()) add(HistoryLine("Ekipman", equipment.value))
                if (person.value.isNotBlank()) add(HistoryLine("Kontrol eden", person.value))
                add(HistoryLine("Tamamlanan", "$done / ${list.items.size}"))
                list.items.forEachIndexed { i, item -> add(HistoryLine((if ("${list.id}:$i" in checked) "[x] " else "[ ] ") + item, "")) }
                add(HistoryLine("Kaynak", list.source))
            }
            state.sharePdf(listOf(HistoryEntry(System.currentTimeMillis(), tool, list.title, lines, System.currentTimeMillis())))
        }) {
            Icon(Icons.Outlined.PictureAsPdf, null); Text(" ${tx("PDF paylaş")}")
        }
    }
    Text("${tx("Kaynak")}: ${list.source}", style = MaterialTheme.typography.labelSmall)
}
