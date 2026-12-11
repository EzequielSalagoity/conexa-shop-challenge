package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Observa la cantidad total de unidades en el carrito (la suma de las cantidades, no la cantidad de productos). */
class ObserveCartCountUseCase @Inject constructor(private val repository: CartRepository) {

    operator fun invoke(): Flow<Int> = repository.observeCart()
        .map { items -> items.sumOf { it.quantity } }
        .distinctUntilChanged()
}
