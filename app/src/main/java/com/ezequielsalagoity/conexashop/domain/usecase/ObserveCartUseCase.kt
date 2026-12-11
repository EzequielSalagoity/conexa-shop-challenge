package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Observa los productos del carrito. */
class ObserveCartUseCase @Inject constructor(private val repository: CartRepository) {

    operator fun invoke(): Flow<List<CartItem>> = repository.observeCart()
}
