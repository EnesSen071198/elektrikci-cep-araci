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
import io.github.enessen.cepelektrik.core.calc.CableSize
import io.github.enessen.cepelektrik.core.calc.Compensation
import io.github.enessen.cepelektrik.core.calc.Conductor
import io.github.enessen.cepelektrik.core.calc.Earthing
import io.github.enessen.cepelektrik.core.calc.MotorCurrent
import io.github.enessen.cepelektrik.core.calc.MotorStarter
import io.github.enessen.cepelektrik.core.calc.Phase
import io.github.enessen.cepelektrik.core.calc.References
import io.github.enessen.cepelektrik.core.calc.VoltageDrop

private fun Phase.defaultVoltage() = if (this == Phase.THREE) "400" else "230"

@Composable
fun CableScreen() = ScreenColumn {
    var phase by rememberSaveable { mutableStateOf(Phase.THREE) }
    var method by rememberSaveable { mutableStateOf(AmpacityTables.Method.C) }
    var ins by rememberSaveable { mutableStateOf(AmpacityTables.Insulation.PVC) }
    val ib = rememberField("32")
    val inA = rememberField("")
    val len = rememberField("50")
    val u = rememberField("400")
    val cos = rememberField("0,85")
    val amb = rememberField("30")
    val grp = rememberField("1")
    val lim = rememberField("5")

    ChoiceRow("Besleme", Phase.entries, phase, { it.label }) { phase = it; u.value = it.defaultVoltage() }
    ChoiceRow("Döşeme yöntemi (Installation method)", AmpacityTables.Method.entries, method, { it.name }) { method = it }
    Text(method.label, style = MaterialTheme.typography.bodySmall)
    ChoiceRow("Yalıtım (Insulation)", AmpacityTables.Insulation.entries, ins, { it.label }) { ins = it }
    NumberField("Tasarım akımı Ib (Design current)", ib, "A")
    NumberField("Koruma anma akımı In (boş = Ib)", inA, "A")
    NumberField("Hat uzunluğu (tek yön)", len, "m")
    NumberField("Gerilim (hat)", u, "V")
    NumberField("cos φ", cos)
    NumberField("Ortam sıcaklığı (Ambient)", amb, "°C")
    NumberField("Aynı demetteki devre sayısı (Grouping)", grp)
    NumberField("İzin verilen gerilim düşümü", lim, "%")

    val res = safeCalc {
        CableSize.calculate(
            CableSize.Input(
                designCurrentA = ib.value.toNum()!!,
                protectiveDeviceA = inA.value.toNum(),
                lengthM = len.value.toNum()!!,
                voltageV = u.value.toNum()!!,
                phase = phase,
                cosPhi = cos.value.toNum()!!,
                method = method,
                insulation = ins,
                ambientC = amb.value.toNum()!!.toInt(),
                groupedCircuits = grp.value.toNum()!!.toInt(),
                maxDropPercent = lim.value.toNum()!!,
            ),
        )
    }
    res.onSuccess { r ->
        ResultCard(
            "Önerilen kesit: ${r.sectionMm2.fmt(1)} mm² Cu",
            listOf(
                "Belirleyen kriter" to if (r.governing == CableSize.Governing.THERMAL) "Isıl (akım)" else "Gerilim düşümü",
                "Isıl kritere göre" to "${r.thermalSectionMm2.fmt(1)} mm²",
                "Tablo akımı" to "${r.tableCapacityA.fmt(1)} A",
                "k_sıcaklık × k_grup" to "${r.temperatureFactor.fmt(2)} × ${r.groupingFactor.fmt(2)}",
                "Düzeltilmiş Iz" to "${r.correctedCapacityA.fmt(1)} A",
                "Gerilim düşümü" to "%${r.dropPercent.fmt(2)}",
            ),
        )
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    FormulaCard(References.CABLE)
    if (!AmpacityTables.VERIFIED) {
        Note(AmpacityTables.VERIFICATION_NOTE + " Proje/teklif için basılı standartla kontrol et.", warning = true)
    }
}

@Composable
fun VoltageDropScreen() = ScreenColumn {
    var phase by rememberSaveable { mutableStateOf(Phase.THREE) }
    var cond by rememberSaveable { mutableStateOf(Conductor.CU) }
    val i = rememberField("50")
    val len = rememberField("100")
    val s = rememberField("16")
    val u = rememberField("400")
    val cos = rememberField("0,85")

    ChoiceRow("Besleme", Phase.entries, phase, { it.label }) { phase = it; u.value = it.defaultVoltage() }
    ChoiceRow("İletken", Conductor.entries, cond, { it.label }) { cond = it }
    NumberField("Yük akımı Ib", i, "A")
    NumberField("Hat uzunluğu (tek yön)", len, "m")
    NumberField("Kesit", s, "mm²")
    NumberField("Gerilim (hat)", u, "V")
    NumberField("cos φ", cos)

    safeCalc {
        VoltageDrop.calculate(
            VoltageDrop.Input(i.value.toNum()!!, len.value.toNum()!!, s.value.toNum()!!, u.value.toNum()!!, cos.value.toNum()!!, phase, cond),
        )
    }.onSuccess { r ->
        val ok = r.dropPercent <= VoltageDrop.LIMIT_OTHER_PERCENT
        ResultCard(
            "ΔU = %${r.dropPercent.fmt(2)} ${if (ok) "✓" else "✗"}",
            listOf(
                "Düşüm (hat)" to "${r.dropV.fmt(2)} V",
                "Uç gerilimi" to "${r.receivingEndV.fmt(1)} V",
            ),
        )
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    FormulaCard(References.VOLTAGE_DROP)
}

@Composable
fun MotorScreen() = ScreenColumn {
    var phase by rememberSaveable { mutableStateOf(Phase.THREE) }
    val p = rememberField("15")
    val u = rememberField("400")
    val cos = rememberField("0,85")
    val eff = rememberField("92")

    ChoiceRow("Besleme", Phase.entries, phase, { it.label }) { phase = it; u.value = it.defaultVoltage() }
    NumberField("Mil gücü (etiket)", p, "kW")
    NumberField("Gerilim (hat)", u, "V")
    NumberField("cos φ (etiket)", cos)
    NumberField("Verim η (etiket)", eff, "%")

    safeCalc {
        MotorCurrent.calculate(MotorCurrent.Input(p.value.toNum()!!, u.value.toNum()!!, cos.value.toNum()!!, eff.value.toNum()!! / 100.0, phase))
    }.onSuccess { r ->
        ResultCard(
            "In ≈ ${r.ratedCurrentA.fmt(1)} A",
            listOf(
                "Şebekeden çekilen güç" to "${r.inputPowerKw.fmt(2)} kW",
                "Görünür güç" to "${r.apparentPowerKva.fmt(2)} kVA",
                "DOL kalkış (6–8×In)" to "${r.dolStartRangeA.start.fmt(0)}–${r.dolStartRangeA.endInclusive.fmt(0)} A",
                "Yıldız-üçgen kalkış (≈1/3)" to "${r.starDeltaStartRangeA.start.fmt(0)}–${r.starDeltaStartRangeA.endInclusive.fmt(0)} A",
            ),
        )
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    FormulaCard(References.MOTOR)
    Note("Termik röle ayarı etiket akımına (In) göre yapılır, hesaplanan değere göre değil.", warning = true)

    HorizontalDivider()
    Text(tx("Yol verme ve ekipman seçimi"), style = MaterialTheme.typography.titleMedium)
    var method by rememberSaveable { mutableStateOf(MotorStarter.Method.DOL) }
    var duty by rememberSaveable { mutableStateOf(MotorStarter.Duty.NORMAL) }
    var heavyStart by rememberSaveable { mutableStateOf(false) }
    val nameplate = rememberField("")
    NumberField("Etiket akımı In (boş = hesaplanan)", nameplate, "A")
    ChoiceRow("Yöntem", MotorStarter.Method.entries, method, { it.label }) { method = it }
    if (method == MotorStarter.Method.VFD) {
        ChoiceRow("Yük tipi", MotorStarter.Duty.entries, duty, { it.label }) { duty = it }
    } else {
        ChoiceRow("Kalkış", listOf(false, true), heavyStart, { if (it) "Uzun / ağır kalkış" else "Normal kalkış" }) { heavyStart = it }
    }
    safeCalc {
        val inA = nameplate.value.toNum() ?: MotorCurrent.calculate(
            MotorCurrent.Input(p.value.toNum()!!, u.value.toNum()!!, cos.value.toNum()!!, eff.value.toNum()!! / 100.0, phase),
        ).ratedCurrentA
        MotorStarter.select(inA, method, duty, heavyStart)
    }.onSuccess { r ->
        ResultCard(
            r.method.label,
            buildList {
                r.contactors.forEach { c ->
                    add("${c.role} (${c.currentA.fmt(1)} A)" to (c.ratingA?.let { "AC-3 ≥ $it A" } ?: "> 630 A"))
                }
                r.overloadSettingA?.let { add("Termik ayarı Ir" to "${it.fmt(1)} A") }
                r.startingCurrentRangeA?.let { add("Kalkış akımı" to "${it.start.fmt(0)}–${it.endInclusive.fmt(0)} A") }
                r.vfdMinCurrentA?.let { add("Sürücü sürekli akımı" to "≥ ${it.fmt(1)} A") }
            },
        )
        r.notes.forEach { Note(it) }
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    FormulaCard(References.MOTOR_STARTER)
}

@Composable
fun CompensationScreen() = ScreenColumn {
    var conn by rememberSaveable { mutableStateOf(Compensation.Connection.DELTA) }
    val p = rememberField("100")
    val c1 = rememberField("0,75")
    val c2 = rememberField("0,98")
    val u = rememberField("400")
    val kwh = rememberField("")
    val kvarh = rememberField("")

    Text(tx("Kondansatör gücü"), style = MaterialTheme.typography.titleMedium)
    NumberField("Aktif güç P", p, "kW")
    NumberField("Mevcut cos φ1", c1)
    NumberField("Hedef cos φ2", c2)
    NumberField("Gerilim (hat)", u, "V")
    ChoiceRow("Kondansatör bağlantısı", Compensation.Connection.entries, conn, { if (it == Compensation.Connection.DELTA) "Üçgen (Δ)" else "Yıldız (Y)" }) { conn = it }

    safeCalc {
        Compensation.calculate(Compensation.Input(p.value.toNum()!!, c1.value.toNum()!!, c2.value.toNum()!!, u.value.toNum()!!, connection = conn))
    }.onSuccess { r ->
        ResultCard(
            "Qc = ${r.requiredKvar.fmt(1)} kVAr",
            listOf(
                "Faz başına kapasite" to "${r.capacitancePerPhaseUf.fmt(0)} µF",
                "Kondansatör hat akımı" to "${r.capacitorLineCurrentA.fmt(1)} A",
                "Reaktif oran önce → sonra" to "%${r.reactiveRatioBeforePercent.fmt(1)} → %${r.reactiveRatioAfterPercent.fmt(1)}",
                "Görünür güç azalması" to "%${r.apparentPowerReductionPercent.fmt(1)}",
            ),
        )
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    HorizontalDivider()
    Text(tx("Sayaç / fatura kontrolü"), style = MaterialTheme.typography.titleMedium)
    NumberField("Aktif enerji", kwh, "kWh")
    NumberField("Endüktif reaktif enerji", kvarh, "kVArh")
    safeCalc { Compensation.fromMeter(kwh.value.toNum()!!, kvarh.value.toNum()!!) }.onSuccess { m ->
        ResultCard(
            "Endüktif oran %${m.ratioPercent.fmt(1)} ${if (m.overLimit) "✗ sınır aşıldı" else "✓"}",
            listOf("Ortalama cos φ" to m.averageCosPhi.fmt(3)),
        )
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    FormulaCard(References.COMPENSATION)
    if (!Compensation.TR_LIMITS_VERIFIED) {
        Note(
            "Endüktif %${Compensation.TR_INDUCTIVE_RATIO_LIMIT_PERCENT.fmt(0)} / kapasitif %${Compensation.TR_CAPACITIVE_RATIO_LIMIT_PERCENT.fmt(0)} sınırı " +
                "EPDK düzenlemesine dayanır ama bağlantı gücüne göre değişebilir; dağıtım şirketinden teyit et.",
            warning = true,
        )
    }
    Note("Harmonik yüklü panolarda (çok sayıda VFD) detuned / filtreli kompanzasyon gerekir; düz kondansatör rezonansa girebilir.", warning = true)
}

@Composable
fun EarthingScreen() = ScreenColumn {
    val rho = rememberField("100")
    val l = rememberField("3")
    val d = rememberField("16")
    val n = rememberField("1")
    val strip = rememberField("")
    val idn = rememberField("30")
    val u0 = rememberField("230")
    val inA = rememberField("16")
    val zs = rememberField("")
    var curve by rememberSaveable { mutableStateOf(Earthing.McbCurve.C) }

    Text(tx("Çubuk / şerit elektrot"), style = MaterialTheme.typography.titleMedium)
    NumberField("Toprak özdirenci ρ", rho, "Ω·m")
    Note(Earthing.TYPICAL_SOIL_RESISTIVITY.joinToString(" · ") { "${it.first} ≈ ${it.second.fmt(0)}" })
    NumberField("Çubuk boyu L", l, "m")
    NumberField("Çubuk çapı d", d, "mm")
    NumberField("Çubuk sayısı (aralık ≥ 2L)", n)
    safeCalc {
        val r1 = Earthing.rodResistance(rho.value.toNum()!!, l.value.toNum()!!, d.value.toNum()!!)
        r1 to Earthing.parallelRodsIdeal(r1, n.value.toNum()!!.toInt())
    }.onSuccess { (r1, rn) ->
        ResultCard("Çubuk: ${r1.fmt(1)} Ω", listOf("Paralel (ideal, alt sınır)" to "${rn.fmt(1)} Ω"))
    }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }
    NumberField("Şerit uzunluğu (opsiyonel)", strip, "m")
    safeCalc { Earthing.stripResistanceApprox(rho.value.toNum()!!, strip.value.toNum()!!) }
        .onSuccess { ResultCard("Şerit ≈ ${it.fmt(1)} Ω", emptyList()) }

    HorizontalDivider()
    Text(tx("TT sistemi: RA · IΔn ≤ 50 V"), style = MaterialTheme.typography.titleMedium)
    NumberField("Kaçak akım rölesi IΔn", idn, "mA")
    safeCalc { Earthing.ttMaxEarthResistance(idn.value.toNum()!!) }
        .onSuccess { ResultCard("RA ≤ ${it.fmt(0)} Ω", emptyList()) }

    HorizontalDivider()
    Text(tx("TN sistemi: Zs ≤ U0 / Ia"), style = MaterialTheme.typography.titleMedium)
    NumberField("U0 (faz-nötr)", u0, "V")
    NumberField("MCB anma akımı In", inA, "A")
    ChoiceRow("MCB eğrisi", Earthing.McbCurve.entries, curve, { it.name }) { curve = it }
    NumberField("Ölçülen Zs (opsiyonel)", zs, "Ω")
    safeCalc { Earthing.tnLoopCheck(u0.value.toNum()!!, inA.value.toNum()!!, curve, zs.value.toNum()) }
        .onSuccess { r ->
            ResultCard(
                "Zs max = ${r.maxLoopImpedanceOhm.fmt(2)} Ω" + when (r.ok) { true -> " ✓"; false -> " ✗"; null -> "" },
                listOf("Ia (ani açma)" to "${r.tripCurrentA.fmt(0)} A", "Eğri" to curve.label),
            )
        }.onFailure { if (it !is NullPointerException) ErrorText(it.message ?: "Hesaplanamadı") }

    FormulaCard(References.EARTHING)
    Note("Hesap ön boyutlandırma içindir; kabul için topraklama ölçer ile ölçüm şarttır.", warning = true)
}
