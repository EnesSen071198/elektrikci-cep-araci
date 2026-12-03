package io.github.enessen.cepelektrik.core.calc

/**
 * Bir hesabın dayandığı formüller ve standart maddeleri.
 * Her hesap ekranının altında gösterilir: kullanıcı sonucun nereden geldiğini görür.
 */
data class CalcReference(
    val formulas: List<String>,
    val standards: List<String>,
    val assumptions: List<String> = emptyList(),
)

object References {

    val CABLE = CalcReference(
        formulas = listOf(
            "Ib ≤ In ≤ Iz",
            "Iz = I_tablo · k_sıcaklık · k_grup",
            "Seçilen kesit = max(S_ısıl, S_gerilim düşümü)",
        ),
        standards = listOf(
            "IEC 60364-5-52:2009 / TS HD 60364-5-52, madde 523 (akım taşıma kapasitesi)",
            "Ek B, Tablo B.52.2–B.52.5 (yöntem C), B.52.10–B.52.12 (yöntem E)",
            "Tablo B.52.14 (ortam sıcaklığı), Tablo B.52.17 (gruplama)",
            "IEC 60364-4-43, madde 433.1 (aşırı yük koruması koordinasyonu)",
        ),
        assumptions = listOf(
            "Bakır iletken, havada 30 °C referans",
            "Kısa devre ısıl dayanımı ayrıca kontrol edilmelidir (IEC 60364-4-43, 434.5.2)",
        ),
    )

    val VOLTAGE_DROP = CalcReference(
        formulas = listOf(
            "u = b · (ρ1 · L / S · cosφ + λ · L · sinφ) · Ib",
            "Δu% = 100 · u / U0",
            "b = 1 (trifaze), 2 (monofaze); ρ1 = 1,25 · ρ20; λ = 0,08 mΩ/m",
        ),
        standards = listOf(
            "IEC 60364-5-52:2009, madde 525 ve Ek G (G.52.1 sınırlar, G.52.2 formül)",
        ),
        assumptions = listOf(
            "ρ20: Cu 0,018 · Al 0,029 Ω·mm²/m",
            "Sınır (kamu AG şebekesi): aydınlatma %3, diğer %5; özel trafo: %6 / %8",
        ),
    )

    val MOTOR = CalcReference(
        formulas = listOf(
            "Trifaze: I = P / (√3 · U · η · cosφ)",
            "Monofaze: I = P / (U · η · cosφ)",
            "Kalkış: DOL ≈ 6–8 · In, yıldız-üçgen ≈ DOL / 3",
        ),
        standards = listOf(
            "Etiket değerleri: IEC 60034-1 (anma değerleri), verim sınıfı IEC 60034-30-1",
        ),
        assumptions = listOf("P = mil gücü (etiketteki kW)", "Kalkış çarpanları tipik değerdir, etiketteki IA/IN esas alınır"),
    )

    val COMPENSATION = CalcReference(
        formulas = listOf(
            "Qc = P · (tanφ1 − tanφ2)",
            "Üçgen: C = Qc / (3 · ω · U²) · Yıldız: C = Qc / (ω · U²)",
            "Ic = Qc / (√3 · U) · Reaktif oran = kVArh / kWh",
        ),
        standards = listOf(
            "Kondansatörler: IEC 60831-1",
            "TR reaktif sınırları: EPDK, Elektrik Piyasası Tüketici Hizmetleri Yönetmeliği",
        ),
        assumptions = listOf("Harmoniksiz şebeke; VFD yoğun panoda detuned filtre gerekir"),
    )

    val EARTHING = CalcReference(
        formulas = listOf(
            "Çubuk (Dwight): R = ρ / (2πL) · (ln(8L/d) − 1)",
            "Şerit (yaklaşık): R ≈ 2ρ / L",
            "TT: RA · IΔn ≤ 50 V · TN: Zs · Ia ≤ U0",
        ),
        standards = listOf(
            "IEC 60364-4-41:2005, madde 411.4.4 (TN), 411.5.3 (TT), Tablo 41.1 (kesme süreleri)",
            "IEC 60898-1 (MCB B/C/D ani açma bölgeleri)",
            "Elektrik Tesislerinde Topraklamalar Yönetmeliği (TR)",
        ),
        assumptions = listOf("Homojen toprak; paralel çubuklarda karşılıklı etki ihmal (ideal alt sınır)"),
    )
}
