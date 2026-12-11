package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.Product
import javax.inject.Inject

/** Deriva las categorías de los productos ya cargados, sin otra llamada a la API. */
class GetCategoriesUseCase @Inject constructor() {

    operator fun invoke(products: List<Product>): List<String> = products.map { it.category }.distinct().sorted()
}
