package io.github.enessen.cepelektrik.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.enessen.cepelektrik.core.calc.References
import io.github.enessen.cepelektrik.core.calc.Transformer

@Composable
fun TransformerScreen() = ScreenColumn {
    val kw = rememberField("500")
    val demand = rememberField("0,8")
    val cos = rememberField("0,9")
    val reserve = rememberField("20")
    val lv = rememberField("400")
    val hv = rememberField("34500")
    val uk = rememberField("")

    Text(tx("Yük"), style = MaterialTheme.typography.titleMedium)
    NumberField("Kurulu güç", kw, "kW")
    NumberField("Eşzamanlılık katsayısı", demand)
    NumberField("cos φ", cos)
    NumberField("Rezerv", reserve, "%")

    val sel = safeCalc { Transformer.select(kw.value.toNum()!!, demand.value.toNum()!!, cos.value.toNum()!!, reserve.value.toNum()!!) }
    sel.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    sel.onSuccess { s ->
        ResultCard(
            s.selectedKva?.let { "$it kVA" } ?: tx("Tek trafo yetmez"),
            listOf(
                "Yük gücü (S)" to "${s.loadKva.fmt(0)} kVA",
                "Rezervli gerekli güç" to "${s.requiredKva.fmt(0)} kVA",
                "Yüklenme oranı" to (s.loadingPercent?.let { "%${it.fmt(1)}" } ?: "—"),
            ),
        )
        if (s.selectedKva == null) Note("3150 kVA üstü: yükü birden çok trafoya böl veya OG dağıtımı planla.", warning = true)
    }

    HorizontalDivider()
    Text(tx("Akımlar ve kısa devre"), style = MaterialTheme.typography.titleMedium)
    NumberField("AG gerilimi", lv, "V")
    NumberField("OG gerilimi", hv, "V")
    NumberField("uk (boşsa IEC 60076-5 minimumu)", uk, "%")
    sel.getOrNull()?.selectedKva?.let { kva ->
        safeCalc {
            val s = kva.toDouble()
            val u = uk.value.toNum() ?: Transformer.minUk(s)
            listOf(
                "uk" to "%${u.fmt(1)}",
                "AG anma akımı" to "${Transformer.ratedCurrent(s, lv.value.toNum()!!).fmt(0)} A",
                "OG anma akımı" to "${Transformer.ratedCurrent(s, hv.value.toNum()!!).fmt(1)} A",
                "AG kısa devre akımı (Isc)" to "${(Transformer.secondaryIsc(s, lv.value.toNum()!!, u) / 1000).fmt(1)} kA",
            )
        }.onSuccess { ResultCard("$kva kVA", it) }
            .onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    }
    Note("AG ana şalterinin kesme kapasitesi (Icu) hesaplanan Isc'den büyük olmalı; 'Kısa Devre & Şalter' aracıyla devam et.")
    FormulaCard(References.TRANSFORMER)
}
