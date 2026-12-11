package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import javax.inject.Inject

/**
 * Filtra y ordena el catálogo en memoria.
 * [category] null significa todas las categorías; [query] vacío no filtra por texto.
 * [sort] null conserva el orden que devolvió la API.
 */
class FilterProductsUseCase @Inject constructor() {

    operator fun invoke(
        products: List<Product>,
        category: String? = null,
        query: String = "",
        sort: ProductSort? = null
    ): List<Product> {
        val trimmedQuery = query.trim()
        val filtered = products.filter { product ->
            (category == null || product.category == category) &&
                (trimmedQuery.isEmpty() || product.title.contains(trimmedQuery, ignoreCase = true))
        }
        return when (sort) {
            null -> filtered
            ProductSort.NAME_ASC -> filtered.sortedBy { it.title.lowercase() }
            ProductSort.NAME_DESC -> filtered.sortedByDescending { it.title.lowercase() }
            ProductSort.PRICE_ASC -> filtered.sortedBy { it.priceUsd }
            ProductSort.PRICE_DESC -> filtered.sortedByDescending { it.priceUsd }
        }
    }
}
