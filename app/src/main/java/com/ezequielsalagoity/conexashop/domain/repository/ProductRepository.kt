package com.ezequielsalagoity.conexashop.domain.repository

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del catálogo. Lo define el dominio y lo implementa la capa data.
 * Offline-first: la caché local es la fuente de verdad y la red solo la actualiza.
 */
interface ProductRepository {
    /** Emite los productos guardados (en el orden de la API) cada vez que cambian. */
    fun observeProducts(): Flow<List<Product>>

    /** Pide el catálogo a la API y reemplaza la caché. Si falla, la caché queda como estaba. */
    suspend fun refresh(): DataResult<Unit>
}
