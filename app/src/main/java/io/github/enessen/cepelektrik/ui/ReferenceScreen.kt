package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.data.ReferenceTables

@Composable
fun ReferenceScreen() = ScreenColumn {
    val ip = rememberField("IP54")
    OutlinedTextField(
        value = ip.value,
        onValueChange = { ip.value = it },
        label = { Text(tx("IP kodu çöz (ör. IP65, IPX5)")) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth(),
    )
    if (ip.value.isNotBlank()) {
        safeCalc { ReferenceTables.explainIp(ip.value) }
            .onSuccess { lines -> ResultCard(ip.value.uppercase(), lines.map { it to "" }) }
            .onFailure { ErrorText(it.message ?: "Geçersiz kod") }
    }
    ReferenceTables.ALL.forEach { TableCard(it) }
}

@Composable
private fun TableCard(t: ReferenceTables.Table) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            t.rows.forEach { r ->
                Row {
                    Text(r.key, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(96.dp))
                    Text(r.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text("Kaynak: ${t.source}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
