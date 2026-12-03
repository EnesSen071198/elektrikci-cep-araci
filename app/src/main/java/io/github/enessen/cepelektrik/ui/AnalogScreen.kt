package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.enessen.cepelektrik.core.calc.AnalogScaling
import io.github.enessen.cepelektrik.core.calc.References

@Composable
fun AnalogScreen() = ScreenColumn {
    val lrv = rememberField("0")
    val urv = rememberField("5")
    val unit = rememberField("m")
    var sqrt by rememberSaveable { mutableStateOf(false) }
    val ma = rememberField("12")
    val value = rememberField("")
    var raw by rememberSaveable { mutableStateOf(AnalogScaling.RawRange.S7) }
    val rawIn = rememberField("")
    val supply = rememberField("24")
    val txMin = rememberField("12")

    Text(tx("Ölçüm aralığı (LRV / URV)"), style = MaterialTheme.typography.titleMedium)
    NumberField("4 mA değeri (LRV)", lrv)
    NumberField("20 mA değeri (URV)", urv)
    OutlinedTextField(
        value = unit.value,
        onValueChange = { unit.value = it },
        label = { Text(tx("Birim (m, bar, °C, m³/h…)")) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    ChoiceRow("Karakteristik", listOf(false, true), sqrt, { if (it) "Karekök (debi / dP)" else "Doğrusal" }) { sqrt = it }

    val range = safeCalc { AnalogScaling.Range(lrv.value.toNum()!!, urv.value.toNum()!!) }
    range.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Geçersiz aralık") }
    val u = unit.value.trim()

    HorizontalDivider()
    Text(tx("mA → değer"), style = MaterialTheme.typography.titleMedium)
    NumberField("Ölçülen akım", ma, "mA")
    range.onSuccess { r ->
        ma.value.toNum()?.let { i ->
            val st = AnalogScaling.status(i)
            ResultCard(
                "${AnalogScaling.mAToValue(i, r, sqrt).fmt(3)} $u",
                listOf(
                    "Sinyal yüzdesi" to "%${AnalogScaling.percent(i).fmt(1)}",
                    "Durum (NAMUR NE 43)" to st.label,
                ),
            )
            if (st != AnalogScaling.Status.OK) {
                Note("Sinyal normal ölçüm aralığında değil: kabloyu, besleme gerilimini ve transmitteri kontrol et.", warning = true)
            }
        }
    }

    Text(tx("Değer → mA (simülasyon / kalibrasyon)"), style = MaterialTheme.typography.titleMedium)
    NumberField("Proses değeri", value, u)
    range.onSuccess { r ->
        value.value.toNum()?.let { v -> ResultCard("${AnalogScaling.valueToMa(v, r, sqrt).fmt(3)} mA", emptyList()) }
    }

    HorizontalDivider()
    Text(tx("PLC ham değeri"), style = MaterialTheme.typography.titleMedium)
    ChoiceRow("Analog kart", AnalogScaling.RawRange.entries, raw, { it.label }) { raw = it }
    NumberField("Ham değer (raw)", rawIn)
    range.onSuccess { r ->
        rawIn.value.toNum()?.let { x -> ResultCard("${AnalogScaling.rawToValue(x, raw.min, raw.max, r).fmt(3)} $u", emptyList()) }
        ResultCard(
            "Ölçek: ${raw.min.fmt(0)} → ${r.lrv.fmt(2)} $u · ${raw.max.fmt(0)} → ${r.urv.fmt(2)} $u",
            listOf("Yarı skala (%50) ham değer" to AnalogScaling.valueToRaw(r.lrv + r.span / 2, raw.min, raw.max, r).fmt(0)),
        )
    }

    HorizontalDivider()
    Text(tx("Döngü yük direnci (loop load)"), style = MaterialTheme.typography.titleMedium)
    NumberField("Besleme gerilimi", supply, "V")
    NumberField("Transmitter min. gerilimi", txMin, "V")
    safeCalc { AnalogScaling.maxLoopResistance(supply.value.toNum()!!, txMin.value.toNum()!!) }
        .onSuccess { ResultCard("R_max = ${it.fmt(0)} Ω", emptyList()) }
        .onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    Note("PLC giriş direnci + kablo + bariyer/izolatör direnci toplamı R_max'ı aşmamalı.")

    Note(
        "Sensör + kontrol ünitesi (ör. VEGA seviye ölçer + VEGAMET) veya PLC zincirinde her cihazdaki min/max ayarı " +
            "buradaki LRV/URV ile aynı olmalı; yoksa iki ekranda farklı değer görürsün.",
    )
    FormulaCard(References.ANALOG)
}
