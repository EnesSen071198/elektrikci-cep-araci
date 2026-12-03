package io.github.enessen.cepelektrik.core.calc

/** Modbus RTU yardımcıları: CRC-16, adres dönüşümü, 32-bit değer çözme. */
object Modbus {

    /** "01 03 00 00 00 01" veya "010300000001" → bayt listesi. */
    fun parseHex(text: String): List<Int> {
        val clean = text.replace("0x", "", ignoreCase = true).filter { !it.isWhitespace() && it != ',' && it != '-' }
        require(clean.isNotEmpty()) { "Bayt girilmedi" }
        require(clean.length % 2 == 0) { "Tek sayıda hex karakter: her bayt 2 hane olmalı" }
        require(clean.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) { "Geçersiz hex karakter" }
        return clean.chunked(2).map { it.toInt(16) }
    }

    /** Modbus RTU CRC-16 (polinom 0xA001, başlangıç 0xFFFF). Çerçeveye önce düşük bayt eklenir. */
    fun crc16(bytes: List<Int>): Int {
        var crc = 0xFFFF
        for (b in bytes) {
            crc = crc xor (b and 0xFF)
            repeat(8) { crc = if (crc and 1 != 0) (crc ushr 1) xor 0xA001 else crc ushr 1 }
        }
        return crc
    }

    /** Çerçeveye eklenecek CRC baytları: [düşük, yüksek]. */
    fun crcBytes(bytes: List<Int>): Pair<Int, Int> = crc16(bytes).let { (it and 0xFF) to (it ushr 8) }

    fun hex(b: Int) = "%02X".format(b)

    enum class Table(val label: String, val readFc: String, val writeFc: String) {
        COIL("Coil (0xxxx)", "01", "05 / 15"),
        DISCRETE_INPUT("Discrete input (1xxxx)", "02", "—"),
        INPUT_REGISTER("Input register (3xxxx)", "04", "—"),
        HOLDING_REGISTER("Holding register (4xxxx)", "03", "06 / 16"),
    }

    data class Address(val table: Table, val offset: Int)

    /**
     * 5 haneli (40001) veya 6 haneli (400001) Modicon gösterimini tablo + 0 tabanlı protokol adresine çevirir.
     * 40001 → holding register, offset 0.
     */
    fun parseModicon(ref: String): Address {
        val s = ref.trim()
        require(s.all { it.isDigit() } && (s.length == 5 || s.length == 6)) { "5 veya 6 haneli adres gir (ör. 40001, 400001)" }
        val table = when (s[0]) {
            '0' -> Table.COIL
            '1' -> Table.DISCRETE_INPUT
            '3' -> Table.INPUT_REGISTER
            '4' -> Table.HOLDING_REGISTER
            else -> throw IllegalArgumentException("İlk hane 0, 1, 3 veya 4 olmalı")
        }
        val n = s.substring(1).toInt()
        require(n >= 1) { "Register numarası 1'den başlar" }
        return Address(table, n - 1)
    }

    /** İki 16-bit register → IEEE 754 float. [wordSwap]: düşük word önce gelir (birçok cihazda "CDAB"). */
    fun wordsToFloat(first: Int, second: Int, wordSwap: Boolean): Float {
        requireIn("Register 1", first.toDouble(), 0.0, 65535.0); requireIn("Register 2", second.toDouble(), 0.0, 65535.0)
        val (hi, lo) = if (wordSwap) second to first else first to second
        return Float.fromBits((hi shl 16) or lo)
    }

    /** İki 16-bit register → işaretli 32-bit tam sayı. */
    fun wordsToInt32(first: Int, second: Int, wordSwap: Boolean): Int {
        val (hi, lo) = if (wordSwap) second to first else first to second
        return (hi shl 16) or lo
    }
}
