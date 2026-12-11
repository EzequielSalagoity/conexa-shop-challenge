package com.ezequielsalagoity.conexashop.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceConverterTest {

    private val converter = PriceConverter(usdToArsRate = "1645".toBigDecimal())

    @Test
    fun `convierte y deja dos decimales`() {
        assertEquals("180882.75".toBigDecimal(), converter("109.95".toBigDecimal()))
    }

    @Test
    fun `redondea HALF_EVEN hacia el par cuando cae justo en la mitad`() {
        val unitRate = PriceConverter(usdToArsRate = "1".toBigDecimal())

        assertEquals("0.12".toBigDecimal(), unitRate("0.125".toBigDecimal()))
        assertEquals("0.14".toBigDecimal(), unitRate("0.135".toBigDecimal()))
    }

    @Test
    fun `un precio cero queda en cero con escala 2`() {
        assertEquals("0.00".toBigDecimal(), converter("0".toBigDecimal()))
    }
}
