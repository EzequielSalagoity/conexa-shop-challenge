package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Observa el catálogo guardado localmente. */
class ObserveProductsUseCase @Inject constructor(private val repository: ProductRepository) {

    operator fun invoke(): Flow<List<Product>> = repository.observeProducts()
}
