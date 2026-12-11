package com.ezequielsalagoity.conexashop.domain.model

import java.math.BigDecimal

/** Línea del carrito con los importes ya en ARS. */
data class CartLine(val item: CartItem, val unitPriceArs: BigDecimal, val subtotalArs: BigDecimal)

/** Carrito con sus totales: cantidad de unidades e importe total en ARS. */
data class CartSummary(val lines: List<CartLine>, val totalUnits: Int, val totalArs: BigDecimal)
