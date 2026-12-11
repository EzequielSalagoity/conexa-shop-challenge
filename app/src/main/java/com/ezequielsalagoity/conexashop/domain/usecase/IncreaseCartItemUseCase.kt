package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject

/** Suma una unidad a un producto que ya está en el carrito. */
class IncreaseCartItemUseCase @Inject constructor(private val repository: CartRepository) {

    suspend operator fun invoke(productId: Int) = repository.increaseQuantity(productId)
}
