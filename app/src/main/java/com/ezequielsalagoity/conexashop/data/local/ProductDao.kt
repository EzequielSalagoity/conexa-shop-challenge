package com.ezequielsalagoity.conexashop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Caché del catálogo. replaceAll lo reemplaza entero en una transacción: quien observa nunca ve la tabla vacía
 * y desaparecen los productos que la API ya no devuelve.
 */
@Dao
abstract class ProductDao {

    @Query("SELECT * FROM products ORDER BY position")
    abstract fun observeAll(): Flow<List<ProductEntity>>

    @Insert
    protected abstract suspend fun insertAll(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    protected abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(products: List<ProductEntity>) {
        deleteAll()
        insertAll(products)
    }
}
