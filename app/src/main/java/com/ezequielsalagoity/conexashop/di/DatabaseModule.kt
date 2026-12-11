package com.ezequielsalagoity.conexashop.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.ezequielsalagoity.conexashop.data.local.CartDao
import com.ezequielsalagoity.conexashop.data.local.ConexaShopDatabase
import com.ezequielsalagoity.conexashop.data.local.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ConexaShopDatabase =
        Room.databaseBuilder(context, ConexaShopDatabase::class.java, "conexa-shop.db").build()

    @Provides
    fun provideCartDao(database: ConexaShopDatabase): CartDao = database.cartDao()

    @Provides
    fun provideProductDao(database: ConexaShopDatabase): ProductDao = database.productDao()

    /** Una sola instancia por archivo: DataStore falla si dos instancias abren el mismo archivo. */
    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }
}
