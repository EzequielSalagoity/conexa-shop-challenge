package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import javax.inject.Inject

/** Actualiza el catálogo desde la API. Los cambios llegan a la UI a través de [ObserveProductsUseCase]. */
class RefreshProductsUseCase @Inject constructor(private val repository: ProductRepository) {

    suspend operator fun invoke(): DataResult<Unit> = repository.refresh()
}
