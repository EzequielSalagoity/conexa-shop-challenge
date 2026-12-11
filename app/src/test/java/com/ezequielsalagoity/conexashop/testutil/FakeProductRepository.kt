package com.ezequielsalagoity.conexashop.testutil

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria para los tests de ViewModel.
 * El delay (en tiempo virtual) simula la red para poder observar el estado de carga.
 */
class FakeProductRepository(var result: DataResult<List<Product>> = DataResult.Success(emptyList())) :
    ProductRepository {

    var calls = 0
        private set

    override suspend fun getProducts(): DataResult<List<Product>> {
        calls++
        delay(NETWORK_DELAY_MILLIS)
        return result
    }

    private companion object {
        const val NETWORK_DELAY_MILLIS = 100L
    }
}
