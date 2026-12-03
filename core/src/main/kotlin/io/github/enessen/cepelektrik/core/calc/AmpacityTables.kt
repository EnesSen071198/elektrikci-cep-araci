package io.github.enessen.cepelektrik.core.calc

/**
 * Akım taşıma kapasitesi tabloları (current-carrying capacity), bakır iletken,
 * ortam 30 °C havada. Kaynak: IEC 60364-5-52:2009 Ek B / TS HD 60364-5-52.
 *
 *  - Yöntem C (duvar/tava üzerine tutturulmuş, delikli olmayan): Tablo B.52.2 (PVC), B.52.3 (XLPE/EPR)
 *  - Yöntem E (serbest havada çok damarlı kablo, delikli tava): Tablo B.52.10 (PVC), B.52.12 (XLPE/EPR)
 *
 * DOĞRULAMA DURUMU (2026-12-03), bağımsız kaynak: Schneider Electric "Electrical Installation Guide"
 * (electrical-installation.org), IEC tablolarını yeniden yayımlar:
 *  - Yöntem C / PVC / 3 yüklü: Fig. G20 (= Tablo B.52.4) ile 1,5–300 mm² birebir aynı.
 *  - Sıcaklık katsayıları: Fig. G12 (= Tablo B.52.14) ile birebir aynı.
 *  - Gruplama satır 1: Fig. G16 (= Tablo B.52.17) ile birebir aynı.
 *  - Diğer 7 sütun: basitleştirilmiş Tablo C.52.1 (Fig. G21) ile 1,5–240 mm² arasında tutarlı
 *    (C.52.1 değerleri ≤ bu tablo, fark ≤ %3,1). Birebir B tablosu ile değil, 300 mm² çapraz kontrolsüz.
 *  Bu yüzden [VERIFIED] = false kalır; ekranda kısmi doğrulama notu gösterilir.
 */
object AmpacityTables {

    const val VERIFIED = false
    const val VERIFICATION_NOTE =
        "Yöntem C-PVC-3 yüklü sütun, sıcaklık ve gruplama katsayıları IEC tablolarıyla birebir kontrol edildi. " +
            "Diğer sütunlar IEC 60364-5-52 Tablo C.52.1 (basitleştirilmiş) ile %3,1 içinde tutarlı; 300 mm² kontrol edilmedi."
    const val SOURCE = "IEC 60364-5-52:2009 Ek B (Tablo B.52.2–B.52.5, B.52.10–B.52.12, B.52.14, B.52.17)"

    val SECTIONS_MM2 = doubleArrayOf(
        1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0, 120.0, 150.0, 185.0, 240.0, 300.0,
    )

    enum class Method(val label: String) {
        C("C – Duvar / delikli olmayan tava üzerinde"),
        E("E – Serbest havada, delikli tava / merdiven"),
    }

    enum class Insulation(val label: String, val maxTempC: Int) {
        PVC("PVC (70 °C)", 70),
        XLPE("XLPE / EPR (90 °C)", 90),
    }

    /** Yüklü iletken sayısı (loaded conductors): monofaze 2, trifaze 3. */
    enum class Loaded { TWO, THREE }

    private val table: Map<Triple<Method, Insulation, Loaded>, DoubleArray> = mapOf(
        Triple(Method.C, Insulation.PVC, Loaded.TWO) to doubleArrayOf(
            19.5, 27.0, 36.0, 46.0, 63.0, 85.0, 112.0, 138.0, 168.0, 213.0, 258.0, 299.0, 344.0, 392.0, 461.0, 530.0,
        ),
        Triple(Method.C, Insulation.PVC, Loaded.THREE) to doubleArrayOf(
            17.5, 24.0, 32.0, 41.0, 57.0, 76.0, 96.0, 119.0, 144.0, 184.0, 223.0, 259.0, 299.0, 341.0, 403.0, 464.0,
        ),
        Triple(Method.C, Insulation.XLPE, Loaded.TWO) to doubleArrayOf(
            24.0, 33.0, 45.0, 58.0, 80.0, 107.0, 138.0, 171.0, 209.0, 269.0, 328.0, 382.0, 441.0, 506.0, 599.0, 693.0,
        ),
        Triple(Method.C, Insulation.XLPE, Loaded.THREE) to doubleArrayOf(
            22.0, 30.0, 40.0, 51.0, 70.0, 94.0, 119.0, 147.0, 179.0, 229.0, 278.0, 322.0, 371.0, 424.0, 500.0, 576.0,
        ),
        Triple(Method.E, Insulation.PVC, Loaded.TWO) to doubleArrayOf(
            22.0, 30.0, 40.0, 51.0, 70.0, 94.0, 119.0, 148.0, 180.0, 232.0, 282.0, 328.0, 379.0, 434.0, 514.0, 593.0,
        ),
        Triple(Method.E, Insulation.PVC, Loaded.THREE) to doubleArrayOf(
            18.5, 25.0, 34.0, 43.0, 60.0, 80.0, 101.0, 126.0, 153.0, 196.0, 238.0, 276.0, 319.0, 364.0, 430.0, 497.0,
        ),
        Triple(Method.E, Insulation.XLPE, Loaded.TWO) to doubleArrayOf(
            26.0, 36.0, 49.0, 63.0, 86.0, 115.0, 149.0, 185.0, 225.0, 289.0, 352.0, 410.0, 473.0, 542.0, 641.0, 741.0,
        ),
        Triple(Method.E, Insulation.XLPE, Loaded.THREE) to doubleArrayOf(
            23.0, 32.0, 42.0, 54.0, 75.0, 100.0, 127.0, 158.0, 192.0, 246.0, 298.0, 346.0, 399.0, 456.0, 538.0, 621.0,
        ),
    )

    fun capacities(method: Method, insulation: Insulation, loaded: Loaded): DoubleArray =
        table.getValue(Triple(method, insulation, loaded))

    // Tablo B.52.14 — ortam sıcaklığı düzeltme katsayısı (havada, referans 30 °C)
    private val tempPvc = sortedMapOf(
        10 to 1.22, 15 to 1.17, 20 to 1.12, 25 to 1.06, 30 to 1.00, 35 to 0.94,
        40 to 0.87, 45 to 0.79, 50 to 0.71, 55 to 0.61, 60 to 0.50,
    )
    private val tempXlpe = sortedMapOf(
        10 to 1.15, 15 to 1.12, 20 to 1.08, 25 to 1.04, 30 to 1.00, 35 to 0.96, 40 to 0.91,
        45 to 0.87, 50 to 0.82, 55 to 0.76, 60 to 0.71, 65 to 0.65, 70 to 0.58, 75 to 0.50, 80 to 0.41,
    )

    /** Ortam sıcaklığı katsayısı; ara değerlerde güvenli tarafta kalmak için bir üst basamak alınır. */
    fun temperatureFactor(insulation: Insulation, ambientC: Int): Double {
        val t = if (insulation == Insulation.PVC) tempPvc else tempXlpe
        val key = t.keys.firstOrNull { it >= ambientC }
            ?: throw IllegalArgumentException("Ortam sıcaklığı ${t.lastKey()} °C üzerinde: ${insulation.label} için tablo yok")
        return t.getValue(key)
    }

    // Tablo B.52.17 satır 1 — havada veya yüzeyde demet halinde (bunched) devre sayısı
    private val grouping = sortedMapOf(
        1 to 1.00, 2 to 0.80, 3 to 0.70, 4 to 0.65, 5 to 0.60, 6 to 0.57,
        7 to 0.54, 8 to 0.52, 9 to 0.50, 12 to 0.45, 16 to 0.41, 20 to 0.38,
    )

    /** Gruplama katsayısı; tabloda olmayan sayılarda bir üst basamak (daha küçük katsayı) alınır. */
    fun groupingFactor(circuits: Int): Double {
        require(circuits in 1..20) { "Devre sayısı 1–20 arasında olmalı" }
        return grouping.getValue(grouping.keys.first { it >= circuits })
    }
}
