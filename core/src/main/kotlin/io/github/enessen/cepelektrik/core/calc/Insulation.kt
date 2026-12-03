package io.github.enessen.cepelektrik.core.calc

import kotlin.math.pow

/** İzolasyon direnci (Megger) değerlendirmesi: IEEE 43-2013 (döner makineler), IEC 60364-6 (tesisat). */
object Insulation {

    /** Polarizasyon indeksi PI = R(10 dk) / R(1 dk). */
    fun pi(r1min: Double, r10min: Double): Double {
        requirePositive("R(1 dk)", r1min); requirePositive("R(10 dk)", r10min)
        return r10min / r1min
    }

    /** Dielektrik absorpsiyon oranı DAR = R(60 s) / R(30 s). */
    fun dar(r30s: Double, r60s: Double): Double {
        requirePositive("R(30 s)", r30s); requirePositive("R(60 s)", r60s)
        return r60s / r30s
    }

    /**
     * 40 °C'ye düzeltme (IEEE 43-2013 yaklaşımı: direnç her 10 °C artışta yarıya iner).
     * R40 = Rt × 0,5^((40 − t) / 10)
     */
    fun correctTo40(r: Double, tempC: Double): Double {
        requirePositive("Direnç", r); requireIn("Sargı sıcaklığı", tempC, -10.0, 100.0)
        return r * 0.5.pow((40.0 - tempC) / 10.0)
    }

    /** IEEE 43-2013 Tablo 3: önerilen minimum R(1 dk) değerleri, 40 °C'de. */
    enum class Winding(val label: String) {
        RANDOM_LV("Gelişigüzel sarım veya < 1 kV form sarım"),
        FORM_AFTER_1970("1970 sonrası form sarım AC / DC endüvi"),
        OLD("1970 öncesi sargı, alan sargısı vb."),
    }

    /** MΩ cinsinden minimum. [ratedKv] yalnızca [Winding.OLD] için kullanılır (kV + 1). */
    fun minimumMOhm(w: Winding, ratedKv: Double): Double = when (w) {
        Winding.RANDOM_LV -> 5.0
        Winding.FORM_AFTER_1970 -> 100.0
        Winding.OLD -> ratedKv + 1.0
    }

    /** IEEE 43-2013 Tablo 2: minimum PI. Sınıf A → 1,5; B, F, H → 2,0. */
    fun minimumPi(classA: Boolean): Double = if (classA) 1.5 else 2.0

    /** IEEE 43-2013 Tablo 1: sargı anma gerilimine göre DC test gerilimi aralığı (V). */
    fun testVoltage(ratedV: Double): IntRange {
        requirePositive("Anma gerilimi", ratedV)
        return when {
            ratedV < 1000 -> 500..500
            ratedV <= 2500 -> 500..1000
            ratedV <= 5000 -> 1000..2500
            ratedV <= 12000 -> 2500..5000
            else -> 5000..10000
        }
    }

    /** Endüstri pratiği sınıflandırması (standart değil). */
    fun rateDar(dar: Double): String = when {
        dar < 1.0 -> "Kötü"
        dar < 1.25 -> "Şüpheli"
        dar < 1.6 -> "İyi"
        else -> "Çok iyi"
    }

    fun ratePi(pi: Double): String = when {
        pi < 1.0 -> "Tehlikeli"
        pi < 2.0 -> "Şüpheli"
        pi < 4.0 -> "İyi"
        else -> "Çok iyi"
    }

    /** IEC 60364-6 Tablo 6.1: tesisat devreleri için test gerilimi ve minimum direnç. */
    data class InstallRow(val circuit: String, val testV: Int, val minMOhm: Double)

    val INSTALLATION = listOf(
        InstallRow("SELV / PELV", 250, 0.5),
        InstallRow("≤ 500 V (FELV dahil)", 500, 1.0),
        InstallRow("> 500 V", 1000, 1.0),
    )
}
