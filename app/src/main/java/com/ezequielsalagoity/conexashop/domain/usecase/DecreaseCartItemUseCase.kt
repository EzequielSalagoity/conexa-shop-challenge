package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject

/** Resta una unidad del producto; con cantidad 1 lo saca del carrito. */
class DecreaseCartItemUseCase @Inject constructor(private val repository: CartRepository) {

    suspend operator fun invoke(productId: Int) = repository.decreaseQuantity(productId)
}
