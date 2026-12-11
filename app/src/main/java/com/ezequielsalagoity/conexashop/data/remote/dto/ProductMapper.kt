package com.ezequielsalagoity.conexashop.data.remote.dto

import com.ezequielsalagoity.conexashop.data.local.ProductEntity
import com.ezequielsalagoity.conexashop.domain.model.Product

/** Pasa por toString() para que 109.95 quede como 109.95 y no como 109.9500000000000028421709... */
fun ProductDto.toEntity(position: Int): ProductEntity = ProductEntity(
    id = id,
    title = title,
    priceUsd = price.toBigDecimal(),
    category = category,
    imageUrl = image,
    position = position
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    title = title,
    priceUsd = priceUsd,
    category = category,
    imageUrl = imageUrl
)
