package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import javax.inject.Inject

/** Obtiene el catálogo completo de productos. */
class GetProductsUseCase @Inject constructor(private val repository: ProductRepository) {

    suspend operator fun invoke(): DataResult<List<Product>> = repository.getProducts()
}
