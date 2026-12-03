package io.github.enessen.cepelektrik.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.enessen.cepelektrik.core.calc.AmpacityTables
import io.github.enessen.cepelektrik.core.calc.Conductor
import io.github.enessen.cepelektrik.core.calc.ProtectionSelector
import io.github.enessen.cepelektrik.core.calc.References
import io.github.enessen.cepelektrik.core.calc.ShortCircuit

@Composable
fun ShortCircuitScreen() = ScreenColumn {
    val kva = rememberField("1000")
    val uk = rememberField("6")
    val pk = rememberField("")
    val ssc = rememberField("500")
    val len = rememberField("50")
    val s = rememberField("95")
    val par = rememberField("1")
    val spe = rememberField("50")
    var cond by rememberSaveable { mutableStateOf(Conductor.CU) }
    var ins by rememberSaveable { mutableStateOf(AmpacityTables.Insulation.PVC) }
    val ib = rememberField("63")
    val iz = rememberField("")
    val t = rememberField("0,1")
    var load by rememberSaveable { mutableStateOf(ProtectionSelector.Load.GENERAL) }

    Text(tx("Kaynak (trafo)"), style = MaterialTheme.typography.titleMedium)
    NumberField("Trafo gücü Sn", kva, "kVA")
    NumberField("Kısa devre gerilimi uk", uk, "%")
    NumberField("Yük kayıpları Pk (opsiyonel)", pk, "W")
    NumberField("OG şebeke kısa devre gücü", ssc, "MVA")

    Text(tx("Kablo (trafodan arıza noktasına)"), style = MaterialTheme.typography.titleMedium)
    ChoiceRow("İletken", Conductor.entries, cond, { it.label }) { cond = it }
    NumberField("Uzunluk", len, "m")
    NumberField("Faz kesiti", s, "mm²")
    NumberField("Paralel kablo sayısı", par)
    NumberField("PE kesiti (TN min. hata için)", spe, "mm²")

    val sc = safeCalc {
        ShortCircuit.calculate(
            ShortCircuit.Source(kva.value.toNum()!!, uk.value.toNum()!!, pk.value.toNum(), networkMva = ssc.value.toNum()!!),
            len.value.toNum()?.let {
                ShortCircuit.Cable(it, s.value.toNum()!!, par.value.toNum()?.toInt() ?: 1, cond, spe.value.toNum())
            },
        )
    }
    sc.onSuccess { r ->
        ResultCard(
            "Isc3 (hat sonu) = ${r.iscEndKa.fmt(2)} kA",
            buildList {
                add("Trafo çıkışında Isc3" to "${r.iscTransformerKa.fmt(2)} kA")
                add("ΣR / ΣX" to "${r.rTotalMOhm.fmt(2)} / ${r.xTotalMOhm.fmt(2)} mΩ")
                r.minFaultA?.let { add("TN min. faz-PE hata akımı" to "${it.fmt(0)} A") }
            },
        )
        if (r.assumedTransformerR) Note("Pk girilmedi: trafo direnci Rtr ≈ 0,3·Ztr varsayıldı.")
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    Text(tx("Koruma cihazı seçimi (MCB / MCCB)"), style = MaterialTheme.typography.titleMedium)
    NumberField("Tasarım akımı Ib", ib, "A")
    NumberField("Kablo Iz (opsiyonel, Kablo Kesiti ekranından)", iz, "A")
    ChoiceRow("Yük tipi", ProtectionSelector.Load.entries, load, { it.label }) { load = it }
    sc.onSuccess { r ->
        safeCalc { ProtectionSelector.select(ib.value.toNum()!!, r.iscEndKa, load, iz.value.toNum()) }
            .onSuccess { p ->
                ResultCard(
                    "${p.deviceType}: ${p.ratedA} A" + (p.curve?.let { " · $it eğrisi" } ?: ""),
                    listOf(
                        "Gereken kesme kapasitesi" to (p.minBreakingKa?.let { "≥ ${it.fmt(0)} kA" } ?: "aşıldı ✗"),
                        "In ≤ Iz" to when (p.cableOk) { true -> "✓"; false -> "✗"; null -> "Iz girilmedi" },
                    ),
                )
                p.notes.forEach { Note(it, warning = true) }
            }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    }

    HorizontalDivider()
    Text(tx("Kısa devre ısıl dayanımı"), style = MaterialTheme.typography.titleMedium)
    ChoiceRow("Yalıtım", AmpacityTables.Insulation.entries, ins, { it.label }) { ins = it }
    NumberField("Açma süresi t", t, "s")
    sc.onSuccess { r ->
        safeCalc {
            val k = ShortCircuit.kFactor(cond, ins)
            val smin = ShortCircuit.minSectionThermal(r.iscEndKa * 1000.0, t.value.toNum()!!, k)
            k to smin
        }.onSuccess { (k, smin) ->
            val sNow = s.value.toNum()
            ResultCard(
                "S ≥ ${smin.fmt(1)} mm²" + (sNow?.let { if (it >= smin) " ✓" else " ✗" } ?: ""),
                listOf("k (Tablo 43A)" to k.fmt(0)),
            )
        }
    }
    Note("MCB'ler genelde 10 ms altında açar; MCCB'de üretici I²t eğrisini kullan.")
    FormulaCard(References.SHORT_CIRCUIT)
}
