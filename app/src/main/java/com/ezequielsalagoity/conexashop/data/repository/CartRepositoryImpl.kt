package com.ezequielsalagoity.conexashop.data.repository

import com.ezequielsalagoity.conexashop.data.local.CartDao
import com.ezequielsalagoity.conexashop.data.local.CartItemEntity
import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Carrito en Room. Room ejecuta las funciones suspend y los Flow fuera del hilo principal. */
class CartRepositoryImpl @Inject constructor(private val dao: CartDao) : CartRepository {

    override fun observeCart(): Flow<List<CartItem>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun addProduct(product: Product) {
        dao.addOrIncrement(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                imageUrl = product.imageUrl,
                unitPriceUsd = product.priceUsd,
                quantity = 1,
                addedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun decreaseQuantity(productId: Int) {
        dao.decrementOrDelete(productId)
    }

    override suspend fun increaseQuantity(productId: Int) {
        dao.increment(productId)
    }

    override suspend fun removeProduct(productId: Int) {
        dao.delete(productId)
    }

    override suspend fun clear() {
        dao.deleteAll()
    }
}

private fun CartItemEntity.toDomain() = CartItem(
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    unitPriceUsd = unitPriceUsd,
    quantity = quantity
)
