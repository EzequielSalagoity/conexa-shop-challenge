package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject

/** Saca el producto del carrito, sin importar la cantidad. */
class RemoveFromCartUseCase @Inject constructor(private val repository: CartRepository) {

    suspend operator fun invoke(productId: Int) = repository.removeProduct(productId)
}
