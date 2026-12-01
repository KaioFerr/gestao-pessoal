package com.gestaopessoal.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatosTest {
    @Test
    fun `converte formatos brasileiros e internacionais`() {
        assertEquals(123456L, textoParaCentavos("1.234,56"))
        assertEquals(123456L, textoParaCentavos("1234,56"))
        assertEquals(123456L, textoParaCentavos("1234.56"))
        assertEquals(1000L, textoParaCentavos("R$ 10"))
        assertEquals(150000000L, textoParaCentavos("1.500.000"))
        assertEquals(5L, textoParaCentavos("0,05"))
    }

    @Test
    fun `arredonda para duas casas`() {
        assertEquals(1001L, textoParaCentavos("10,005"))
    }

    @Test
    fun `rejeita entradas invalidas`() {
        assertNull(textoParaCentavos(""))
        assertNull(textoParaCentavos("abc"))
        assertNull(textoParaCentavos("-5"))
    }

    @Test
    fun `ida e volta do texto editavel`() {
        assertEquals("1234,56", centavosParaTexto(123456))
        assertEquals(123456L, textoParaCentavos(centavosParaTexto(123456)))
    }
}
