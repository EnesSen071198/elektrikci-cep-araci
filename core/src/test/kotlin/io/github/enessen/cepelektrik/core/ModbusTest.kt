package io.github.enessen.cepelektrik.core

import io.github.enessen.cepelektrik.core.calc.Modbus
import io.github.enessen.cepelektrik.core.data.OfflineData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModbusTest {
    @Test fun crc_knownFrames() {
        // 01 03 00 00 00 01 → CRC 84 0A (yaygın örnek çerçeve)
        assertEquals(0x84 to 0x0A, Modbus.crcBytes(Modbus.parseHex("01 03 00 00 00 01")))
        // 01 03 00 00 00 0A → C5 CD
        assertEquals(0xC5 to 0xCD, Modbus.crcBytes(Modbus.parseHex("01030000000A")))
    }

    @Test fun modiconAddress() {
        assertEquals(Modbus.Address(Modbus.Table.HOLDING_REGISTER, 0), Modbus.parseModicon("40001"))
        assertEquals(Modbus.Address(Modbus.Table.INPUT_REGISTER, 99), Modbus.parseModicon("300100"))
        assertEquals(Modbus.Address(Modbus.Table.COIL, 9), Modbus.parseModicon("00010"))
    }

    @Test fun floatDecode() {
        assertEquals(10.0f, Modbus.wordsToFloat(0x4120, 0x0000, wordSwap = false))
        assertEquals(10.0f, Modbus.wordsToFloat(0x0000, 0x4120, wordSwap = true))
        assertEquals(-2, Modbus.wordsToInt32(0xFFFF, 0xFFFE, wordSwap = false))
    }

    @Test fun sheets_load() {
        val s = OfflineData.automationSheets.sheets
        assertTrue(s.size >= 6)
        s.forEach { assertTrue(it.title, it.source.isNotBlank() && it.rows.isNotEmpty()) }
    }
}
