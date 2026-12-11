package com.ezequielsalagoity.conexashop.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

/** Producto cacheado. [position] guarda el orden en que lo devolvió la API (el orden "Destacados"). */
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val priceUsd: BigDecimal,
    val category: String,
    val imageUrl: String,
    val position: Int
)
