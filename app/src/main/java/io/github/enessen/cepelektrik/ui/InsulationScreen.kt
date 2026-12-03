package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.calc.Insulation
import io.github.enessen.cepelektrik.core.calc.References

@Composable
fun InsulationScreen() = ScreenColumn {
    val ratedV = rememberField("400")
    var winding by rememberSaveable { mutableStateOf(Insulation.Winding.RANDOM_LV) }
    var classA by rememberSaveable { mutableStateOf(false) }
    val temp = rememberField("25")
    val r1 = rememberField("")
    val r10 = rememberField("")
    val r30 = rememberField("")
    val r60 = rememberField("")

    Text(tx("Motor / sargı"), style = MaterialTheme.typography.titleMedium)
    NumberField("Anma gerilimi", ratedV, "V")
    ratedV.value.toNum()?.takeIf { it > 0 }?.let { v ->
        val tv = Insulation.testVoltage(v)
        val txt = if (tv.first == tv.last) "${tv.first} V DC" else "${tv.first}–${tv.last} V DC"
        ResultCard("${tx("Test gerilimi")}: $txt", emptyList())
    }
    ChoiceRow("Sargı tipi", Insulation.Winding.entries, winding, { it.label }) { winding = it }
    ChoiceRow("Yalıtım sınıfı", listOf(true, false), classA, { if (it) "A" else "B / F / H" }) { classA = it }
    NumberField("Sargı sıcaklığı", temp, "°C")

    HorizontalDivider()
    Text(tx("1 dakika ölçümü"), style = MaterialTheme.typography.titleMedium)
    NumberField("R (1 dk)", r1, "MΩ")
    safeCalc {
        val r = r1.value.toNum()!!
        val r40 = Insulation.correctTo40(r, temp.value.toNum()!!)
        val min = Insulation.minimumMOhm(winding, (ratedV.value.toNum() ?: 400.0) / 1000.0)
        Triple(r40, min, r40 >= min)
    }.onSuccess { (r40, min, ok) ->
        ResultCard(
            "R40 = ${r40.fmt(1)} MΩ",
            listOf(
                "Minimum (IEEE 43, Tablo 3)" to "${min.fmt(1)} MΩ",
                "Sonuç" to if (ok) "Uygun" else "Düşük: kurut / temizle, tekrar ölç",
            ),
        )
        if (r40 > 5000) Note("R1dk 5000 MΩ'un üzerinde: PI anlamlı olmayabilir (IEEE 43).")
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    Text(tx("Polarizasyon indeksi (PI)"), style = MaterialTheme.typography.titleMedium)
    NumberField("R (10 dk)", r10, "MΩ")
    safeCalc { Insulation.pi(r1.value.toNum()!!, r10.value.toNum()!!) }
        .onSuccess { pi ->
            val min = Insulation.minimumPi(classA)
            ResultCard(
                "PI = ${pi.fmt(2)}",
                listOf(
                    "Minimum (IEEE 43, Tablo 2)" to min.fmt(1),
                    "Sonuç" to if (pi >= min) "Uygun" else "Yetersiz",
                    "Saha sınıfı" to Insulation.ratePi(pi),
                ),
            )
        }
        .onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    Text(tx("Dielektrik absorpsiyon oranı (DAR)"), style = MaterialTheme.typography.titleMedium)
    NumberField("R (30 s)", r30, "MΩ")
    NumberField("R (60 s)", r60, "MΩ")
    safeCalc { Insulation.dar(r30.value.toNum()!!, r60.value.toNum()!!) }
        .onSuccess { d -> ResultCard("DAR = ${d.fmt(2)}", listOf("Saha sınıfı" to Insulation.rateDar(d))) }
        .onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(tx("Tesisat devreleri (IEC 60364-6, Tablo 6.1)"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Insulation.INSTALLATION.forEach { r ->
                Row(Modifier.fillMaxWidth()) {
                    Text(r.circuit, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text("${r.testV} V DC  ·  ≥ ${r.minMOhm.fmt(1)} MΩ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    Note("Ölçümden önce VFD, kondansatör, PLC kartı ve elektronik koruma rölelerini devreden ayır; megger gerilimi elektroniği bozar.", warning = true)
    Note("Ölçümden sonra sargıyı en az test süresi kadar topraklayarak deşarj et.", warning = true)
    FormulaCard(References.INSULATION)
}
