package com.ezequielsalagoity.conexashop.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFormatterTest {

    // NumberFormat separa el símbolo con un espacio duro (U+00A0); se normaliza para comparar.
    private fun format(value: String) = value.toBigDecimal().formatAsArs().replace(' ', ' ')

    @Test
    fun `usa punto de miles, coma decimal y signo peso`() {
        assertEquals("$ 180.867,75", format("180867.75"))
    }

    @Test
    fun `siempre muestra dos decimales`() {
        assertEquals("$ 1.645,00", format("1645"))
    }
}
