package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.enessen.cepelektrik.core.calc.Converters
import io.github.enessen.cepelektrik.core.calc.Converters.Color as Band

private fun Band.swatch(): Color = when (this) {
    Band.BLACK -> Color(0xFF000000); Band.BROWN -> Color(0xFF7B4A12); Band.RED -> Color(0xFFD32F2F)
    Band.ORANGE -> Color(0xFFF57C00); Band.YELLOW -> Color(0xFFFBC02D); Band.GREEN -> Color(0xFF388E3C)
    Band.BLUE -> Color(0xFF1976D2); Band.VIOLET -> Color(0xFF7B1FA2); Band.GREY -> Color(0xFF9E9E9E)
    Band.WHITE -> Color(0xFFFFFFFF); Band.GOLD -> Color(0xFFC9A227); Band.SILVER -> Color(0xFFBDBDBD)
}

@Composable
private fun Bands(colors: List<Band>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        colors.forEach {
            Box(Modifier.size(width = 18.dp, height = 36.dp).background(it.swatch(), RoundedCornerShape(3.dp)))
        }
        Text(colors.joinToString(" · ") { it.label }, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ConverterScreen() = ScreenColumn {
    // Güç
    Text(tx("Güç: kW ↔ HP"), style = MaterialTheme.typography.titleMedium)
    val kw = rememberField("7,5")
    val hp = rememberField("")
    NumberField("kW", kw, "kW")
    kw.value.toNum()?.let {
        ResultCard("${Converters.kwToHp(it).fmt(2)} hp", listOf("Metrik beygir (PS / BG)" to Converters.kwToPs(it).fmt(2)))
    }
    NumberField("HP", hp, "hp")
    hp.value.toNum()?.let { ResultCard("${Converters.hpToKw(it).fmt(3)} kW", emptyList()) }

    HorizontalDivider()
    Text(tx("Kesit: AWG ↔ mm²"), style = MaterialTheme.typography.titleMedium)
    var awg by rememberSaveable { mutableStateOf(10) }
    ChoiceRow("AWG", Converters.AWG_RANGE.filter { it <= 24 && (it <= 0 || it % 2 == 0) }, awg, { if (it > 0) "$it" else "${1 - it}/0" }) { awg = it }
    val area = Converters.awgAreaMm2(awg)
    ResultCard(
        "${Converters.awgLabel(awg)} = ${area.fmt(3)} mm²",
        listOf(
            "Çap" to "${Converters.awgDiameterMm(awg).fmt(3)} mm",
            "Karşılayan IEC kesit" to (Converters.iecEquivalentAtLeast(area)?.let { "${it.fmt(1)} mm²" } ?: "> 300 mm²"),
        ),
    )
    val mm2 = rememberField("")
    NumberField("mm² → en yakın AWG", mm2, "mm²")
    mm2.value.toNum()?.takeIf { it > 0 }?.let {
        val n = Converters.mm2ToNearestAwg(it)
        ResultCard(Converters.awgLabel(n), listOf("AWG kesiti" to "${Converters.awgAreaMm2(n).fmt(3)} mm²"))
    }
    Note("AWG kesitleri IEC kesitleriyle birebir eşleşmez; akım taşıma için daima eşit veya büyük IEC kesiti seç.", warning = true)

    HorizontalDivider()
    Text(tx("Direnç renk kodu"), style = MaterialTheme.typography.titleMedium)
    val digitColors = Band.entries.filter { it.digit != null }
    var five by rememberSaveable { mutableStateOf(false) }
    var d1 by rememberSaveable { mutableStateOf(Band.YELLOW) }
    var d2 by rememberSaveable { mutableStateOf(Band.VIOLET) }
    var d3 by rememberSaveable { mutableStateOf(Band.BLACK) }
    var mul by rememberSaveable { mutableStateOf(Band.RED) }
    var tol by rememberSaveable { mutableStateOf(Band.GOLD) }
    ChoiceRow("Bant sayısı", listOf(false, true), five, { if (it) "5 bant" else "4 bant" }) { five = it }
    ChoiceRow("1. rakam", digitColors, d1, { it.label }) { d1 = it }
    ChoiceRow("2. rakam", digitColors, d2, { it.label }) { d2 = it }
    if (five) ChoiceRow("3. rakam", digitColors, d3, { it.label }) { d3 = it }
    ChoiceRow("Çarpan", Band.entries.filter { it.multiplierExp != null }, mul, { it.label }) { mul = it }
    ChoiceRow("Tolerans", Band.entries.filter { it.tolerancePercent != null }, tol, { it.label }) { tol = it }
    val digits = if (five) listOf(d1, d2, d3) else listOf(d1, d2)
    safeCalc { Converters.decodeResistor(digits, mul, tol) }.onSuccess { r ->
        ResultCard(
            Converters.formatOhms(r.ohms) + (r.tolerancePercent?.let { " ±%${it.fmt(2)}" } ?: ""),
            emptyList(),
        )
        Bands(digits + mul + tol)
    }

    val ohm = rememberField("")
    NumberField("Değer → renk (4 bant)", ohm, "Ω")
    ohm.value.toNum()?.let { v -> safeCalc { Converters.encodeResistor4(v) }.onSuccess { Bands(it) } }

    HorizontalDivider()
    Text(tx("Sıcaklık ve basınç"), style = MaterialTheme.typography.titleMedium)
    val c = rememberField("")
    NumberField("°C", c, "°C")
    c.value.toNum()?.let { ResultCard("${Converters.cToF(it).fmt(1)} °F", emptyList()) }
    val bar = rememberField("")
    NumberField("bar", bar, "bar")
    bar.value.toNum()?.let { ResultCard("${Converters.barToPsi(it).fmt(2)} psi", listOf("kPa" to (it * 100).fmt(1))) }

    Note("1 hp = 745,7 W (imperial), 1 PS = 735,5 W. AWG: ASTM B258. Renk kodu: IEC 60062.")
}
