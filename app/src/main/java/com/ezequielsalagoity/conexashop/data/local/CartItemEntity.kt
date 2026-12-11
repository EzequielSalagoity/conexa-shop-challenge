package com.ezequielsalagoity.conexashop.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

/** Fila de la tabla del carrito. [addedAt] mantiene el orden en que se agregaron los productos. */
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val imageUrl: String,
    val unitPriceUsd: BigDecimal,
    val quantity: Int,
    val addedAt: Long
)
