package com.ezequielsalagoity.conexashop.testutil

import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Carrito en memoria con la misma lógica que Room: sumar inserta o incrementa, restar en 1 quita el producto. */
class FakeCartRepository : CartRepository {

    val items = MutableStateFlow<List<CartItem>>(emptyList())

    override fun observeCart(): Flow<List<CartItem>> = items

    override suspend fun addProduct(product: Product) {
        items.update { current ->
            if (current.any { it.productId == product.id }) {
                current.map { if (it.productId == product.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                current + CartItem(product.id, product.title, product.imageUrl, product.priceUsd, quantity = 1)
            }
        }
    }

    override suspend fun decreaseQuantity(productId: Int) {
        items.update { current ->
            current.mapNotNull { item ->
                when {
                    item.productId != productId -> item
                    item.quantity > 1 -> item.copy(quantity = item.quantity - 1)
                    else -> null
                }
            }
        }
    }

    override suspend fun increaseQuantity(productId: Int) {
        items.update { current ->
            current.map { if (it.productId == productId) it.copy(quantity = it.quantity + 1) else it }
        }
    }

    override suspend fun removeProduct(productId: Int) {
        items.update { current -> current.filterNot { it.productId == productId } }
    }

    override suspend fun clear() {
        items.value = emptyList()
    }
}
