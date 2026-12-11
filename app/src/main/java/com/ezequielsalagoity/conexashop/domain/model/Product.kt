package com.ezequielsalagoity.conexashop.domain.model

import java.math.BigDecimal

/**
 * Producto del catálogo con solo los campos que usa la app.
 * El precio queda en USD como BigDecimal para no perder precisión.
 */
data class Product(val id: Int, val title: String, val priceUsd: BigDecimal, val category: String, val imageUrl: String)
