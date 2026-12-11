package com.ezequielsalagoity.conexashop.domain.repository

import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.model.Product
import kotlinx.coroutines.flow.Flow

/** Contrato del carrito. La implementación lo persiste en Room. */
interface CartRepository {
    /** Emite el carrito cada vez que cambia. */
    fun observeCart(): Flow<List<CartItem>>

    /** Agrega una unidad: si el producto no estaba, lo inserta con cantidad 1. */
    suspend fun addProduct(product: Product)

    /** Quita una unidad: si la cantidad era 1, saca el producto del carrito. */
    suspend fun decreaseQuantity(productId: Int)

    /** Suma una unidad a un producto que ya está en el carrito. */
    suspend fun increaseQuantity(productId: Int)

    /** Saca el producto del carrito sin importar la cantidad. */
    suspend fun removeProduct(productId: Int)

    /** Vacía el carrito. */
    suspend fun clear()
}
