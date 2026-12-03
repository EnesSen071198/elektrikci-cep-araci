package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

/** Ondalık giriş: virgül ve nokta kabul edilir. */
fun String.toNum(): Double? = trim().replace(',', '.').toDoubleOrNull()

fun Double.fmt(digits: Int = 2): String = String.format(Locale("tr", "TR"), "%.${digits}f", this)

@Composable
fun rememberField(initial: String): MutableState<String> = rememberSaveable { mutableStateOf(initial) }

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun NumberField(label: String, state: MutableState<String>, unit: String = "") {
    OutlinedTextField(
        value = state.value,
        onValueChange = { state.value = it },
        label = { Text(tx(label)) },
        suffix = { if (unit.isNotEmpty()) Text(unit) },
        singleLine = true,
        isError = state.value.isNotEmpty() && state.value.toNum() == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceRow(label: String, options: List<T>, selected: T, text: (T) -> String, onSelect: (T) -> Unit) {
    Column {
        if (label.isNotEmpty()) Text(tx(label), style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { o ->
                FilterChip(selected = o == selected, onClick = { onSelect(o) }, label = { Text(tx(text(o))) })
            }
        }
    }
}

@Composable
fun ResultCard(title: String, lines: List<Pair<String, String>>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val state = LocalAppState.current
            val tool = LocalToolTitle.current
            val context = androidx.compose.ui.platform.LocalContext.current
            val savedMsg = tx("Geçmişe kaydedildi")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (tool.isNotEmpty()) {
                    androidx.compose.material3.IconButton(onClick = {
                        state.save(tool, title, lines)
                        android.widget.Toast.makeText(context, savedMsg, android.widget.Toast.LENGTH_SHORT).show()
                    }) { Icon(androidx.compose.material.icons.Icons.Outlined.BookmarkAdd, contentDescription = "Kaydet") }
                    androidx.compose.material3.IconButton(onClick = {
                        state.shareText(buildString {
                            appendLine(tool); appendLine(title)
                            lines.forEach { (k, v) -> appendLine(if (v.isBlank()) "• $k" else "• $k: $v") }
                        })
                    }) { Icon(androidx.compose.material.icons.Icons.Outlined.Share, contentDescription = "Paylaş") }
                }
            }
            lines.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tx(k), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(tx(v), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun Note(text: String, warning: Boolean = false) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            if (warning) Icons.Outlined.WarningAmber else Icons.Outlined.Info,
            contentDescription = null,
            tint = if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(tx(text), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ErrorText(msg: String) {
    Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}

/** Hesabı güvenle çalıştırır: eksik giriş → null, geçersiz giriş → hata mesajı. */
inline fun <R> safeCalc(block: () -> R): Result<R> = runCatching(block)

@Composable
fun FormulaCard(ref: io.github.enessen.cepelektrik.core.calc.CalcReference) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(tx("Formül (Formula)"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            ref.formulas.forEach {
                Text(it, style = MaterialTheme.typography.bodyMedium, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }
            Text(tx("Standart (Standard)"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            ref.standards.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            if (ref.assumptions.isNotEmpty()) {
                Text(tx("Varsayımlar"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                ref.assumptions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
