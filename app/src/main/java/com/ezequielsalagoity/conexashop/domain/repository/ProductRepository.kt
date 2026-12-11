package com.ezequielsalagoity.conexashop.domain.repository

import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product

/** Contrato del catálogo. Lo define el dominio y lo implementa la capa data. */
interface ProductRepository {
    suspend fun getProducts(): DataResult<List<Product>>
}
