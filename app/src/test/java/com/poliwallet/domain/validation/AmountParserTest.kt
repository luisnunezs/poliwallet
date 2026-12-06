package com.poliwallet.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de parseo de importes en texto a centavos Long (CP-02: formato inválido). */
class AmountParserTest {

    @Test
    fun `parsea enteros y decimales validos a centavos`() {
        assertEquals(AmountParseResult.Valid(0L), AmountParser.parseToMinor("0"))
        assertEquals(AmountParseResult.Valid(12500L), AmountParser.parseToMinor("125"))
        assertEquals(AmountParseResult.Valid(12550L), AmountParser.parseToMinor("125.5"))
        assertEquals(AmountParseResult.Valid(12550L), AmountParser.parseToMinor("125.50"))
        assertEquals(AmountParseResult.Valid(100000L), AmountParser.parseToMinor("  1000  "))
        assertEquals(AmountParseResult.Valid(50L), AmountParser.parseToMinor("0.50"))
        assertEquals(AmountParseResult.Valid(5L), AmountParser.parseToMinor("0.05"))
    }

    @Test
    fun `rechaza vacio y espacios`() {
        assertEquals(AmountParseResult.Empty, AmountParser.parseToMinor(""))
        assertEquals(AmountParseResult.Empty, AmountParser.parseToMinor("   "))
    }

    @Test
    fun `rechaza negativos, letras, mas de dos decimales y separadores invalidos`() {
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("-5"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("-12.50"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("abc"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("12.345"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("1,200.00"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("12,50"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor("1e3"))
        assertEquals(AmountParseResult.InvalidFormat, AmountParser.parseToMinor(".50"))
    }

    @Test
    fun `rechaza importes por encima del limite o con desbordamiento`() {
        assertEquals(AmountParseResult.TooLarge, AmountParser.parseToMinor("99999999999999999999"))
        assertEquals(AmountParseResult.TooLarge, AmountParser.parseToMinor("10000000001"))
    }
}
