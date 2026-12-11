package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCartSummaryUseCaseTest {

    private val getCartSummary = GetCartSummaryUseCase(PriceConverter(usdToArsRate = "1645".toBigDecimal()))

    private fun item(id: Int, priceUsd: String, quantity: Int) = CartItem(
        productId = id,
        title = "P$id",
        imageUrl = "",
        unitPriceUsd = priceUsd.toBigDecimal(),
        quantity = quantity
    )

    @Test
    fun `calcula subtotales y total en ARS`() {
        val summary = getCartSummary(listOf(item(1, "109.95", 2), item(2, "9.99", 1)))

        // 109.95 × 1645 = 180867.75 → × 2 = 361735.50; 9.99 × 1645 = 16433.55
        assertEquals("180867.75".toBigDecimal(), summary.lines[0].unitPriceArs)
        assertEquals("361735.50".toBigDecimal(), summary.lines[0].subtotalArs)
        assertEquals("16433.55".toBigDecimal(), summary.lines[1].subtotalArs)
        assertEquals("378169.05".toBigDecimal(), summary.totalArs)
        assertEquals(3, summary.totalUnits)
    }

    @Test
    fun `redondea el precio unitario antes de multiplicar por la cantidad`() {
        val summary = GetCartSummaryUseCase(PriceConverter(usdToArsRate = "1".toBigDecimal()))(
            listOf(item(1, "0.125", 3))
        )

        // 0.125 → 0.12 (HALF_EVEN) y 0.12 × 3 = 0.36; multiplicar primero daría 0.375 → 0.38.
        assertEquals("0.36".toBigDecimal(), summary.totalArs)
    }

    @Test
    fun `un carrito vacío suma cero`() {
        val summary = getCartSummary(emptyList())

        assertEquals("0.00".toBigDecimal(), summary.totalArs)
        assertEquals(0, summary.totalUnits)
    }
}
