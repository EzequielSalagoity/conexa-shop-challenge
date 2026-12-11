package com.ezequielsalagoity.conexashop.domain.model

import java.math.BigDecimal

/**
 * Producto en el carrito. Guarda una copia de los datos del producto (y su precio en USD al momento de agregarlo)
 * para que el carrito se vea completo sin red y aunque el catálogo no esté cargado.
 */
data class CartItem(
    val productId: Int,
    val title: String,
    val imageUrl: String,
    val unitPriceUsd: BigDecimal,
    val quantity: Int
)
