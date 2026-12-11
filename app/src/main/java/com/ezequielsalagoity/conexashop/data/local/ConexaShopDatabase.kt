package com.ezequielsalagoity.conexashop.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Versión 2: suma la caché del catálogo. La AutoMigration compara los esquemas exportados en app/schemas
 * y crea la tabla nueva sin tocar el carrito guardado.
 */
@Database(
    entities = [CartItemEntity::class, ProductEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
@TypeConverters(Converters::class)
abstract class ConexaShopDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    abstract fun productDao(): ProductDao
}
