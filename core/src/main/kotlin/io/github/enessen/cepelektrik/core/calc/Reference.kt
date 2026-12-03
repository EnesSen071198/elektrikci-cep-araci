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

    val SHORT_CIRCUIT = CalcReference(
        formulas = listOf(
            "Isc3 = U20 / (√3 · √(ΣR² + ΣX²))",
            "Şebeke Za = U20²/Ssc · Trafo Ztr = uk·U20²/Sn · Kablo R = ρ20·L/S, X = 0,08 mΩ/m·L",
            "TN min. hata: Ia = 0,8·U0·Sph / (ρ·(1+m)·L), m = Sph/SPE",
            "Isıl dayanım: S ≥ I·√t / k",
            "Seçim: Ib ≤ In ≤ Iz ve Icu ≥ Isc3",
        ),
        standards = listOf(
            "IEC 60909-0 (kısa devre akımları), Schneider EIG bölüm G-4 / F-6.3",
            "IEC 60364-4-43, madde 433.1 (aşırı yük), 434.5.2 ve Tablo 43A (k katsayısı)",
            "IEC 60898-1 (MCB), IEC 60947-2 (MCCB)",
        ),
        assumptions = listOf(
            "Trafo kayıpları girilmezse Rtr ≈ 0,3·Ztr",
            "Maksimum Isc için ρ20 (18,51 mΩ·mm²/m Cu), minimum hata için ρ işletme (22,5)",
            "Motor katkısı ihmal edildi",
        ),
    )

    val MOTOR_STARTER = CalcReference(
        formulas = listOf(
            "DOL: I_kontaktör = In, Ir = In",
            "Y-Δ: I_K1 = I_K2 = In/√3 ≈ 0,58·In, I_K3 ≈ In/3, Ir = 0,58·In",
            "Y-Δ kalkış akımı ve momenti ≈ DOL / 3",
            "VFD: I_sürücü (ND veya HD) ≥ In",
        ),
        standards = listOf(
            "IEC 60947-4-1 (kontaktör ve motor yol vericiler, AC-3 kategorisi, termik sınıfları 10/20/30)",
            "IEC 61800-2 / -5-1 (ayarlanabilir hızlı sürücüler)",
        ),
        assumptions = listOf(
            "Kontaktör basamakları tipik değerdir, üretici kataloğundaki AC-3 400 V değeriyle teyit et",
            "VFD modeli seçimi üretici kataloğundan yapılır; uygulama yalnız minimum akımı verir",
        ),
    )

    val ANALOG = CalcReference(
        formulas = listOf(
            "Değer = LRV + (I − 4)/16 · (URV − LRV)",
            "Karekök: Değer = LRV + √((I − 4)/16) · (URV − LRV)",
            "PLC: Değer = LRV + (raw − rawMin)/(rawMax − rawMin) · (URV − LRV)",
            "R_max döngü = (U_besleme − U_min) / 20 mA",
        ),
        standards = listOf(
            "IEC 60381-1 (analog akım sinyalleri 4–20 mA)",
            "NAMUR NE 43 (arıza sinyal seviyeleri: 3,8–20,5 mA ölçüm, ≤3,6 / ≥21 mA arıza)",
        ),
        assumptions = listOf(
            "Siemens S7 analog girişte 4–20 mA = 0–27648; diğer PLC'lerde kart kılavuzuna bak",
            "Transmitter minimum besleme gerilimi cihaz etiketinden/kılavuzundan alınır",
        ),
    )

    val UNBALANCE = CalcReference(
        formulas = listOf(
            "U_ort = (U12 + U23 + U31) / 3",
            "Dengesizlik % = max|U − U_ort| / U_ort × 100",
            "P_izin = P_n × k_düşürme",
        ),
        standards = listOf(
            "NEMA MG 1, madde 14.36 ve Şekil 14-1 (güç düşürme eğrisi)",
            "IEC 60034-26 (gerilim dengesizliğinin etkileri)",
        ),
        assumptions = listOf(
            "Katsayılar grafikten okunmuştur (yaklaşık); kritik işte NEMA MG 1 Şekil 14-1 ile kontrol et",
            "Küçük gerilim dengesizliği, motorda bunun 6–10 katı akım dengesizliği doğurabilir",
        ),
    )

    val INSULATION = CalcReference(
        formulas = listOf(
            "PI = R(10 dk) / R(1 dk)",
            "DAR = R(60 s) / R(30 s)",
            "R40 = Rt × 0,5^((40 − t) / 10)",
        ),
        standards = listOf(
            "IEEE 43-2013: Tablo 1 (test gerilimi), Tablo 2 (min. PI), Tablo 3 (min. R1dk)",
            "IEC 60364-6:2016, Tablo 6.1 (tesisat izolasyon direnci)",
        ),
        assumptions = listOf(
            "Sıcaklık düzeltmesi IEEE 43'ün yaklaşık 'her 10 °C'de yarıya iner' kuralıdır",
            "R1dk > 5000 MΩ ise PI anlamlı olmayabilir (IEEE 43)",
            "PI/DAR sınıfları (Şüpheli/İyi/Çok iyi) endüstri pratiğidir, standart değildir",
            "Ölçümden sonra sargıyı en az test süresi kadar topraklayarak deşarj et",
        ),
    )

    val TRANSFORMER = CalcReference(
        formulas = listOf(
            "S_yük = P_kurulu × k_eş / cos φ",
            "S_gerekli = S_yük × (1 + rezerv)",
            "In = S / (√3 · U)",
            "Isc ≈ In / uk",
        ),
        standards = listOf(
            "IEC 60076-1 (güç trafoları, genel; anma değerleri)",
            "IEC 60076-5:2006, Tablo 1 (minimum kısa devre empedansı)",
            "IEC 60909-0 (kısa devre hesabında trafo empedansı)",
        ),
        assumptions = listOf(
            "Isc hesabında OG şebekesi sonsuz güçlü kabul edilir; gerçek değer biraz daha düşüktür",
            "Eşzamanlılık katsayısı tesis tipine göre seçilir; motor kalkışları ve harmonikler ayrıca değerlendirilmeli",
            "Ekonomik çalışma için yüklenme genelde %60–80 aralığında hedeflenir (saha pratiği)",
        ),
    )
}
