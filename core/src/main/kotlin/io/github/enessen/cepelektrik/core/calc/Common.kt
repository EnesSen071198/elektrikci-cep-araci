package io.github.enessen.cepelektrik.core.calc

import kotlin.math.acos
import kotlin.math.sqrt
import kotlin.math.tan

/** Besleme tipi (supply type). */
enum class Phase(val label: String) {
    SINGLE("Monofaze (1~)"),
    THREE("Trifaze (3~)"),
}

/** İletken malzemesi (conductor material). */
enum class Conductor(val label: String, val rho20: Double) {
    /** ρ20 Ω·mm²/m. IEC 60364-5-52 Ek G: hesapta ρ1 = 1,25 × ρ20 alınır. */
    CU("Bakır (Cu)", 0.018),
    AL("Alüminyum (Al)", 0.029);

    /** Gerilim düşümü hesabında kullanılan özdirenç, ~normal çalışma sıcaklığında. */
    val rhoOperating: Double get() = 1.25 * rho20
}

internal val SQRT3: Double = sqrt(3.0)

internal fun tanPhi(cosPhi: Double): Double = tan(acos(cosPhi))

internal fun requireIn(name: String, value: Double, min: Double, max: Double) {
    require(value.isFinite() && value >= min && value <= max) {
        "$name $min ile $max arasında olmalı (girilen: $value)"
    }
}

internal fun requirePositive(name: String, value: Double) {
    require(value.isFinite() && value > 0.0) { "$name sıfırdan büyük olmalı (girilen: $value)" }
}
