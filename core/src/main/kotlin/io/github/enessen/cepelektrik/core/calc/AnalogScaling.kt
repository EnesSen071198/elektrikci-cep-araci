package io.github.enessen.cepelektrik.core.calc

import kotlin.math.sqrt

/**
 * 4–20 mA analog sinyal ölçeklendirme (scaling).
 *
 *  Değer = LRV + (I − 4) / 16 · (URV − LRV)
 *  I     = 4 + 16 · (Değer − LRV) / (URV − LRV)
 *  Karekök (debi, fark basınç): Değer = LRV + √((I − 4)/16) · (URV − LRV)
 *  PLC ham değer: Değer = LRV + (raw − rawMin) / (rawMax − rawMin) · (URV − LRV)
 *
 * Arıza sınırları NAMUR NE 43: ölçüm 3,8–20,5 mA; ≤ 3,6 mA veya ≥ 21,0 mA cihaz arızası.
 */
object AnalogScaling {

    const val NE43_MEAS_LOW = 3.8
    const val NE43_MEAS_HIGH = 20.5
    const val NE43_FAIL_LOW = 3.6
    const val NE43_FAIL_HIGH = 21.0

    enum class Status(val label: String) {
        OK("Normal ölçüm"),
        UNDER("Ölçüm aralığı altında (3,6–3,8 mA)"),
        OVER("Ölçüm aralığı üstünde (20,5–21 mA)"),
        FAIL_LOW("Arıza: hat kopuk / sensör arızası (≤ 3,6 mA)"),
        FAIL_HIGH("Arıza: kısa devre / sensör arızası (≥ 21 mA)"),
    }

    /** Yaygın PLC analog giriş ham değer aralıkları (4–20 mA için). */
    enum class RawRange(val label: String, val min: Double, val max: Double) {
        S7("Siemens S7 (0–27648)", 0.0, 27648.0),
        BIT12("12 bit (0–4095)", 0.0, 4095.0),
        BIT15("15 bit (0–32767)", 0.0, 32767.0),
    }

    data class Range(val lrv: Double, val urv: Double) {
        init { require(urv != lrv) { "Alt ve üst değer (LRV/URV) farklı olmalı" } }
        val span get() = urv - lrv
    }

    fun status(mA: Double): Status = when {
        mA <= NE43_FAIL_LOW -> Status.FAIL_LOW
        mA >= NE43_FAIL_HIGH -> Status.FAIL_HIGH
        mA < NE43_MEAS_LOW -> Status.UNDER
        mA > NE43_MEAS_HIGH -> Status.OVER
        else -> Status.OK
    }

    fun mAToValue(mA: Double, range: Range, squareRoot: Boolean = false): Double {
        val frac = (mA - 4.0) / 16.0
        val f = if (squareRoot) sqrt(frac.coerceAtLeast(0.0)) else frac
        return range.lrv + f * range.span
    }

    fun valueToMa(value: Double, range: Range, squareRoot: Boolean = false): Double {
        val frac = (value - range.lrv) / range.span
        return 4.0 + 16.0 * (if (squareRoot) frac * frac else frac)
    }

    fun percent(mA: Double): Double = (mA - 4.0) / 16.0 * 100.0

    fun rawToValue(raw: Double, rawMin: Double, rawMax: Double, range: Range): Double {
        require(rawMax != rawMin) { "Ham değer aralığı geçersiz" }
        return range.lrv + (raw - rawMin) / (rawMax - rawMin) * range.span
    }

    fun valueToRaw(value: Double, rawMin: Double, rawMax: Double, range: Range): Double =
        rawMin + (value - range.lrv) / range.span * (rawMax - rawMin)

    /**
     * Döngüdeki izin verilen en büyük yük direnci (loop load):
     * R_max = (U_besleme − U_min,transmitter) / 0,020 A  (Ω, maksimum akım 20 mA için)
     * Pratikte NE 43 arıza akımı (21–22 mA) için biraz pay bırakılır.
     */
    fun maxLoopResistance(supplyV: Double, transmitterMinV: Double, maxCurrentMa: Double = 20.0): Double {
        require(supplyV > transmitterMinV) { "Besleme gerilimi, transmitter minimum geriliminden büyük olmalı" }
        return (supplyV - transmitterMinV) / (maxCurrentMa / 1000.0)
    }
}
