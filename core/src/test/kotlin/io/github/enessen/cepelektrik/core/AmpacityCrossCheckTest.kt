package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.AmpacityTables
import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Insulation
import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Loaded
import io.github.enessen.cepelektrik.core.calc.AmpacityTables.Method
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uygulamadaki akım tablolarını bağımsız bir kaynakla karşılaştırır:
 * Schneider Electric Electrical Installation Guide (electrical-installation.org),
 * Fig. G20 (= IEC 60364-5-52 Tablo B.52.4) ve Fig. G21 (= Tablo C.52.1, basitleştirilmiş).
 * C.52.1 sütun eşlemesi (IEC): C-PVC3=6, E-PVC3=7, C-PVC2=8, C-XLPE3=9, E-PVC2=9, E-XLPE3=10, C-XLPE2=11, E-XLPE2=12.
 */
class AmpacityCrossCheckTest {

    // Fig. G21 / Tablo C.52.1, bakır, 1,5–240 mm², sütun 6…12
    private val c521: Map<Int, DoubleArray> = mapOf(
        6 to doubleArrayOf(17.0, 23.0, 31.0, 40.0, 54.0, 73.0, 95.0, 117.0, 141.0, 179.0, 216.0, 249.0, 285.0, 324.0, 380.0),
        7 to doubleArrayOf(18.5, 25.0, 34.0, 43.0, 60.0, 80.0, 101.0, 126.0, 153.0, 196.0, 238.0, 276.0, 318.0, 362.0, 424.0),
        8 to doubleArrayOf(19.5, 27.0, 36.0, 46.0, 63.0, 85.0, 110.0, 137.0, 167.0, 213.0, 258.0, 299.0, 344.0, 392.0, 461.0),
        9 to doubleArrayOf(22.0, 30.0, 40.0, 51.0, 70.0, 94.0, 119.0, 147.0, 179.0, 229.0, 278.0, 322.0, 371.0, 424.0, 500.0),
        10 to doubleArrayOf(23.0, 31.0, 42.0, 54.0, 75.0, 100.0, 127.0, 158.0, 192.0, 246.0, 298.0, 346.0, 395.0, 450.0, 538.0),
        11 to doubleArrayOf(24.0, 33.0, 45.0, 58.0, 80.0, 107.0, 135.0, 169.0, 207.0, 268.0, 328.0, 382.0, 441.0, 506.0, 599.0),
        12 to doubleArrayOf(26.0, 36.0, 49.0, 63.0, 86.0, 115.0, 149.0, 185.0, 225.0, 289.0, 352.0, 410.0, 473.0, 542.0, 641.0),
    )

    private val mapping = listOf(
        Triple(Method.E, Insulation.PVC, Loaded.THREE) to 7,
        Triple(Method.C, Insulation.PVC, Loaded.TWO) to 8,
        Triple(Method.C, Insulation.XLPE, Loaded.THREE) to 9,
        Triple(Method.E, Insulation.PVC, Loaded.TWO) to 9,
        Triple(Method.E, Insulation.XLPE, Loaded.THREE) to 10,
        Triple(Method.C, Insulation.XLPE, Loaded.TWO) to 11,
        Triple(Method.E, Insulation.XLPE, Loaded.TWO) to 12,
    )

    @Test fun methodC_PVC_3loaded_matchesB524Exactly() {
        val g20 = doubleArrayOf(
            17.5, 24.0, 32.0, 41.0, 57.0, 76.0, 96.0, 119.0, 144.0, 184.0, 223.0, 259.0, 299.0, 341.0, 403.0, 464.0,
        )
        assertArrayEquals(g20, AmpacityTables.capacities(Method.C, Insulation.PVC, Loaded.THREE), 0.0)
    }

    @Test fun otherColumns_consistentWithSimplifiedTable() {
        for ((key, col) in mapping) {
            val ours = AmpacityTables.capacities(key.first, key.second, key.third)
            val ref = c521.getValue(col)
            for (i in ref.indices) {
                // Basitleştirilmiş tablo hiçbir zaman ayrıntılı tablodan büyük olmamalı, fark ≤ %3,5
                assertTrue("$key ${AmpacityTables.SECTIONS_MM2[i]} mm²: ${ours[i]} < ${ref[i]}", ours[i] >= ref[i])
                assertTrue("$key ${AmpacityTables.SECTIONS_MM2[i]} mm²: fark büyük", (ours[i] - ref[i]) / ours[i] <= 0.035)
            }
        }
    }

    @Test fun temperatureAndGroupingFactors_matchIec() {
        val pvc = mapOf(10 to 1.22, 20 to 1.12, 30 to 1.0, 40 to 0.87, 50 to 0.71, 60 to 0.50)
        val xlpe = mapOf(10 to 1.15, 20 to 1.08, 30 to 1.0, 40 to 0.91, 50 to 0.82, 60 to 0.71, 70 to 0.58, 80 to 0.41)
        pvc.forEach { (t, k) -> assertTrue(AmpacityTables.temperatureFactor(Insulation.PVC, t) == k) }
        xlpe.forEach { (t, k) -> assertTrue(AmpacityTables.temperatureFactor(Insulation.XLPE, t) == k) }
        val grp = mapOf(1 to 1.0, 2 to 0.8, 3 to 0.7, 6 to 0.57, 9 to 0.5, 20 to 0.38)
        grp.forEach { (n, k) -> assertTrue(AmpacityTables.groupingFactor(n) == k) }
    }
}
