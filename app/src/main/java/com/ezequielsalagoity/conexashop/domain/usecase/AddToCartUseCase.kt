package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject

/** Suma una unidad del producto al carrito. */
class AddToCartUseCase @Inject constructor(private val repository: CartRepository) {

    suspend operator fun invoke(product: Product) = repository.addProduct(product)
}
