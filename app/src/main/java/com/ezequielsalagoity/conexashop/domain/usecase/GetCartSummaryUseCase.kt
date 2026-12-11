package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.model.CartLine
import com.ezequielsalagoity.conexashop.domain.model.CartSummary
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Calcula los importes del carrito en ARS.
 * Primero convierte y redondea el precio unitario y después multiplica por la cantidad: así el subtotal coincide
 * con "precio por unidad × cantidad" que ve el usuario, y el total es la suma exacta de los subtotales.
 */
class GetCartSummaryUseCase @Inject constructor(private val convertPrice: PriceConverter) {

    operator fun invoke(items: List<CartItem>): CartSummary {
        val lines = items.map { item ->
            val unitPriceArs = convertPrice(item.unitPriceUsd)
            CartLine(
                item = item,
                unitPriceArs = unitPriceArs,
                subtotalArs = unitPriceArs * item.quantity.toBigDecimal()
            )
        }
        return CartSummary(
            lines = lines,
            totalUnits = items.sumOf { it.quantity },
            totalArs = lines.fold(BigDecimal.ZERO.setScale(2)) { total, line -> total + line.subtotalArs }
        )
    }
}
