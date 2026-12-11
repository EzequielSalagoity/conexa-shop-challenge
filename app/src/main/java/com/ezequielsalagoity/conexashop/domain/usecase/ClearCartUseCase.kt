package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject

/** Vacía el carrito. La confirmación es responsabilidad de la UI. */
class ClearCartUseCase @Inject constructor(private val repository: CartRepository) {

    suspend operator fun invoke() = repository.clear()
}
