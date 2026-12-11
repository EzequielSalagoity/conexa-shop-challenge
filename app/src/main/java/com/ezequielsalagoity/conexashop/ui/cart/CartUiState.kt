package com.ezequielsalagoity.conexashop.ui.cart

import java.math.BigDecimal

sealed interface CartUiState {
    data object Loading : CartUiState

    /** [items] vacío se muestra como carrito vacío. Los importes ya están en ARS. */
    data class Content(val items: List<CartItemUi>, val totalUnits: Int, val totalArs: BigDecimal) : CartUiState
}

data class CartItemUi(
    val productId: Int,
    val title: String,
    val imageUrl: String,
    val quantity: Int,
    val unitPriceArs: BigDecimal,
    val subtotalArs: BigDecimal
)
