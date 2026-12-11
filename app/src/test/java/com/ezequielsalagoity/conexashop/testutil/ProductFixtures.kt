package com.ezequielsalagoity.conexashop.testutil

import com.ezequielsalagoity.conexashop.domain.model.Product

fun product(id: Int = 1, title: String = "Producto $id", price: String = "10.00", category: String = "electronics") =
    Product(
        id = id,
        title = title,
        priceUsd = price.toBigDecimal(),
        category = category,
        imageUrl = "https://fakestoreapi.com/img/$id.jpg"
    )
