package com.ezequielsalagoity.conexashop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Clase abstracta (y no interfaz) para poder tener métodos con @Transaction que combinan varias consultas. */
@Dao
abstract class CartDao {

    /** Room vuelve a emitir cada vez que cambia la tabla. */
    @Query("SELECT * FROM cart_items ORDER BY addedAt")
    abstract fun observeAll(): Flow<List<CartItemEntity>>

    @Insert
    protected abstract suspend fun insert(item: CartItemEntity)

    /** Devuelve la cantidad de filas actualizadas: 0 si el producto no estaba. */
    @Query("UPDATE cart_items SET quantity = quantity + 1 WHERE productId = :productId")
    abstract suspend fun increment(productId: Int): Int

    /** Solo resta si queda al menos 1 unidad; devuelve 0 si no actualizó. */
    @Query("UPDATE cart_items SET quantity = quantity - 1 WHERE productId = :productId AND quantity > 1")
    protected abstract suspend fun decrement(productId: Int): Int

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    abstract suspend fun delete(productId: Int)

    @Query("DELETE FROM cart_items")
    abstract suspend fun deleteAll()

    /** Suma una unidad o inserta el producto, en una sola transacción. */
    @Transaction
    open suspend fun addOrIncrement(item: CartItemEntity) {
        if (increment(item.productId) == 0) insert(item)
    }

    /** Resta una unidad o borra el producto si tenía 1, en una sola transacción. */
    @Transaction
    open suspend fun decrementOrDelete(productId: Int) {
        if (decrement(productId) == 0) delete(productId)
    }
}
