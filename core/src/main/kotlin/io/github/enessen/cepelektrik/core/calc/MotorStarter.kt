package io.github.enessen.cepelektrik.core.calc

/**
 * Motor yol verme (motor starting) ekipmanı seçimi: DOL, yıldız-üçgen (star-delta), VFD.
 *
 * Kurallar:
 *  - Kontaktör: kullanım kategorisi AC-3 (IEC 60947-4-1) anma akımı ≥ kontaktörden geçen akım.
 *  - DOL: tüm kontaktör ve termik In ile seçilir, termik Ir = In.
 *  - Yıldız-üçgen: ana (K1) ve üçgen (K2) kontaktör In/√3 ≈ 0,58·In, yıldız (K3) ≈ In/3;
 *    termik motor sargı devresinde, Ir = 0,58·In. Kalkış akımı ve momenti DOL'un ≈ 1/3'ü.
 *  - VFD: sürücü sürekli akımı ≥ motor In. Normal kullanım (ND, ~%110 aşırı yük) veya
 *    ağır kullanım (HD, ~%150 aşırı yük) sütunu yüke göre seçilir.
 */
object MotorStarter {

    /**
     * Tipik AC-3 kontaktör anma akımı basamakları (A). Üretici serilerine göre değişir;
     * kesin seçim için katalogdaki AC-3 / 400 V değerine bakılmalıdır.
     */
    val TYPICAL_AC3_RATINGS = listOf(
        9, 12, 18, 25, 32, 38, 40, 50, 65, 80, 95, 115, 150, 185, 225, 265, 300, 400, 500, 630,
    )

    enum class Method(val label: String) {
        DOL("Direkt (DOL)"),
        STAR_DELTA("Yıldız-üçgen (Y-Δ)"),
        VFD("Hız kontrol cihazı (VFD)"),
    }

    enum class Duty(val label: String) {
        NORMAL("Normal (pompa, fan)"),
        HEAVY("Ağır (konveyör, kırıcı, vinç)"),
    }

    data class Contactor(val role: String, val currentA: Double, val ratingA: Int?)

    data class Result(
        val method: Method,
        val contactors: List<Contactor>,
        /** Termik röle ayar akımı; VFD'de sürücünün dahili motor koruması kullanılır (null). */
        val overloadSettingA: Double?,
        val startingCurrentRangeA: ClosedFloatingPointRange<Double>?,
        /** VFD için gereken minimum sürücü sürekli akımı. */
        val vfdMinCurrentA: Double?,
        val notes: List<String>,
    )

    private fun pick(current: Double): Int? = TYPICAL_AC3_RATINGS.firstOrNull { it >= current }

    fun select(ratedCurrentA: Double, method: Method, duty: Duty = Duty.NORMAL, heavyStart: Boolean = false): Result {
        requirePositive("Motor In", ratedCurrentA)
        val inA = ratedCurrentA
        val notes = mutableListOf<String>()
        val overloadClass = if (heavyStart) "Class 20 veya 30 (uzun kalkış)" else "Class 10 (standart)"

        return when (method) {
            Method.DOL -> {
                notes += "Termik sınıfı: $overloadClass."
                Result(
                    method, listOf(Contactor("K1 ana", inA, pick(inA))), inA,
                    (inA * 6.0)..(inA * 8.0), null, notes,
                )
            }
            Method.STAR_DELTA -> {
                val phase = inA / SQRT3
                notes += "Termik sargı devresinde (K1 çıkışı) olmalı; hat tarafına konursa Ir = In ayarlanır."
                notes += "Yıldız→üçgen geçiş süresi tipik 5–10 s; motor anma hızının ~%80–90'ına ulaşınca geçilir."
                notes += "Motor etiketinde 400 V'ta üçgen (Δ) bağlantı olmalı (ör. 400/690 V Δ/Y)."
                notes += "Termik sınıfı: $overloadClass."
                Result(
                    method,
                    listOf(
                        Contactor("K1 ana", phase, pick(phase)),
                        Contactor("K2 üçgen", phase, pick(phase)),
                        Contactor("K3 yıldız", inA / 3.0, pick(inA / 3.0)),
                    ),
                    phase,
                    (inA * 2.0)..(inA * 8.0 / 3.0),
                    null,
                    notes,
                )
            }
            Method.VFD -> {
                notes += "Sürücü kataloğunda ${if (duty == Duty.HEAVY) "ağır kullanım (I_Hd)" else "normal kullanım (I_N / I_Ld)"} sütunu ≥ ${"%.1f".format(inA)} A olan modeli seç."
                notes += "Motor koruması sürücünün içindedir (motor termik modeli); ayrı termik gerekmez, motor etiket değerlerini grup 99'a gir."
                notes += "Sürücü giriş sigortası / MCCB, sürücünün Hardware manual tablosuna göre seçilir."
                notes += "Uzun motor kablosunda (tipik > 50–100 m) çıkış filtresi (du/dt) değerlendirilmeli."
                Result(method, listOf(Contactor("Şebeke kontaktörü (opsiyonel)", inA, pick(inA))), null, null, inA, notes)
            }
        }
    }
}
