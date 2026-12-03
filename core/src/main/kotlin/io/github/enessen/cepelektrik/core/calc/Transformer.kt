package io.github.enessen.cepelektrik.core.calc

/** Dağıtım trafosu ön seçimi ve yüklenme oranı. */
object Transformer {

    /** Yaygın dağıtım trafosu güçleri, kVA (IEC 60076 tercih edilen R10 serisi). */
    val STANDARD_KVA = listOf(50, 100, 160, 250, 315, 400, 500, 630, 800, 1000, 1250, 1600, 2000, 2500, 3150)

    /** IEC 60076-5 Tablo 1: anma gücüne göre minimum kısa devre empedansı uk %. */
    fun minUk(kva: Double): Double = when {
        kva <= 630 -> 4.0
        kva <= 1250 -> 5.0
        kva <= 2500 -> 6.0
        else -> 7.0
    }

    data class Selection(
        val loadKva: Double,
        val requiredKva: Double,
        val selectedKva: Int?,
        val loadingPercent: Double?,
    )

    /**
     * S_yük = P_kurulu × k_eşzamanlılık / cos φ ; S_gerekli = S_yük × (1 + rezerv).
     * Seçilen: S_gerekli'den büyük ilk standart güç (yoksa null: birden çok trafo gerekir).
     */
    fun select(installedKw: Double, demandFactor: Double, cosPhi: Double, reservePercent: Double): Selection {
        requirePositive("Kurulu güç", installedKw)
        requireIn("Eşzamanlılık katsayısı", demandFactor, 0.05, 1.0)
        requireIn("cos φ", cosPhi, 0.5, 1.0)
        requireIn("Rezerv", reservePercent, 0.0, 100.0)
        val load = installedKw * demandFactor / cosPhi
        val required = load * (1 + reservePercent / 100.0)
        val sel = STANDARD_KVA.firstOrNull { it >= required }
        return Selection(load, required, sel, sel?.let { load / it * 100.0 })
    }

    /** Anma akımı I = S / (√3 · U). [kva] kVA, [volt] V → A. */
    fun ratedCurrent(kva: Double, volt: Double): Double {
        requirePositive("Güç", kva); requirePositive("Gerilim", volt)
        return kva * 1000.0 / (SQRT3 * volt)
    }

    /** Sekonder üç faz kısa devre akımı (sonsuz güçlü şebeke varsayımı): Isc = In / (uk / 100). A. */
    fun secondaryIsc(kva: Double, volt: Double, ukPercent: Double): Double {
        requireIn("uk", ukPercent, 1.0, 20.0)
        return ratedCurrent(kva, volt) / (ukPercent / 100.0)
    }
}
