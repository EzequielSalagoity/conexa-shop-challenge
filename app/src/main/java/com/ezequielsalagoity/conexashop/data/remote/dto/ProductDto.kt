package com.ezequielsalagoity.conexashop.data.remote.dto

import kotlinx.serialization.Serializable

/** Espejo del JSON de FakeStore. Incluye campos que hoy no se usan para que el DTO refleje la API completa. */
@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String = "",
    val category: String,
    val image: String,
    val rating: RatingDto? = null
)

@Serializable
data class RatingDto(val rate: Double, val count: Int)
