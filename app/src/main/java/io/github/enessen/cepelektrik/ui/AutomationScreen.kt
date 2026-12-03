package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.calc.Modbus
import io.github.enessen.cepelektrik.core.data.CheatSheet
import io.github.enessen.cepelektrik.core.data.OfflineData

@Composable
fun AutomationScreen() = ScreenColumn {
    val book = remember { OfflineData.automationSheets }
    var section by rememberSaveable { mutableStateOf("tools") }
    val keys = listOf("tools") + book.sheets.indices.map { it.toString() }
    ChoiceRow("", keys, section, { if (it == "tools") "Modbus araçları" else book.sheets[it.toInt()].title }) { section = it }

    if (section == "tools") ModbusTools() else SheetCard(book.sheets[section.toInt()])
}

@Composable
private fun ModbusTools() {
    val frame = rememberField("01 03 00 00 00 01")
    val addr = rememberField("40001")
    val w1 = rememberField("16672")
    val w2 = rememberField("0")
    var swap by rememberSaveable { mutableStateOf(false) }

    Text(tx("CRC-16 (Modbus RTU)"), style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(
        value = frame.value,
        onValueChange = { frame.value = it },
        label = { Text(tx("Çerçeve baytları (hex, CRC hariç)")) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.fillMaxWidth(),
    )
    safeCalc { Modbus.parseHex(frame.value) }
        .onSuccess { bytes ->
            val (lo, hi) = Modbus.crcBytes(bytes)
            ResultCard(
                "CRC: ${Modbus.hex(lo)} ${Modbus.hex(hi)}",
                listOf(tx("Tam çerçeve") to (bytes + lo + hi).joinToString(" ") { Modbus.hex(it) }),
            )
        }
        .onFailure { ErrorText(it.message ?: "Geçersiz giriş") }

    HorizontalDivider()
    Text(tx("Register adresi"), style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(addr.value, { addr.value = it }, label = { Text(tx("Modicon adresi (ör. 40001, 300100)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    safeCalc { Modbus.parseModicon(addr.value) }
        .onSuccess { a ->
            ResultCard(
                "${tx("Protokol adresi")}: ${a.offset} (0x${"%04X".format(a.offset)})",
                listOf(
                    "Tablo" to a.table.label,
                    "Okuma fonksiyonu" to a.table.readFc,
                    "Yazma fonksiyonu" to a.table.writeFc,
                ),
            )
        }
        .onFailure { ErrorText(it.message ?: "Geçersiz adres") }

    HorizontalDivider()
    Text(tx("İki register → 32 bit değer"), style = MaterialTheme.typography.titleMedium)
    NumberField("Register 1 (ondalık)", w1)
    NumberField("Register 2 (ondalık)", w2)
    ChoiceRow("Word sırası", listOf(false, true), swap, { if (it) "Düşük word önce (CDAB)" else "Yüksek word önce (ABCD)" }) { swap = it }
    safeCalc {
        val a = w1.value.toNum()!!.toInt(); val b = w2.value.toNum()!!.toInt()
        Modbus.wordsToFloat(a, b, swap) to Modbus.wordsToInt32(a, b, swap)
    }.onSuccess { (f, i) ->
        ResultCard("REAL: $f", listOf("DINT" to i.toString(), "Hex" to "%08X".format(i)))
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    Note("Değer anlamsız çıkıyorsa word sırasını değiştir; cihaz kılavuzunda 'word order' veya 'swap' ayarına bak.")
}

@Composable
private fun SheetCard(s: CheatSheet) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            s.rows.forEach { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(r.key, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(120.dp))
                    Text(r.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }
    }
    s.pitfalls.forEach { Note(it, warning = true) }
    Text("${tx("Kaynak")}: ${s.source}", style = MaterialTheme.typography.labelSmall)
}
