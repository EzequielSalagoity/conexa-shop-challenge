package com.ezequielsalagoity.conexashop.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [CartItemEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class ConexaShopDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
}
