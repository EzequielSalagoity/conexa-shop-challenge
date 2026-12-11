package com.ezequielsalagoity.conexashop.testutil

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Repositorio en memoria para los tests de ViewModel, con la misma lógica offline-first que el real:
 * [cached] hace de Room y [result] es lo que devolvería la API en el próximo refresh.
 * El delay (en tiempo virtual) simula la red para poder observar el estado de carga.
 */
class FakeProductRepository(var result: DataResult<List<Product>> = DataResult.Success(emptyList())) :
    ProductRepository {

    val cached = MutableStateFlow<List<Product>>(emptyList())

    var calls = 0
        private set

    override fun observeProducts(): Flow<List<Product>> = cached

    override suspend fun refresh(): DataResult<Unit> {
        calls++
        delay(NETWORK_DELAY_MILLIS)
        return when (val response = result) {
            is DataResult.Success -> {
                cached.value = response.data
                DataResult.Success(Unit)
            }

            is DataResult.Error -> response
        }
    }

    private companion object {
        const val NETWORK_DELAY_MILLIS = 100L
    }
}
