package com.ezequielsalagoity.conexashop.di

import com.ezequielsalagoity.conexashop.data.local.AppCompatLocaleController
import com.ezequielsalagoity.conexashop.data.local.AppLocaleController
import com.ezequielsalagoity.conexashop.data.repository.CartRepositoryImpl
import com.ezequielsalagoity.conexashop.data.repository.ProductRepositoryImpl
import com.ezequielsalagoity.conexashop.data.repository.SettingsRepositoryImpl
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindAppLocaleController(impl: AppCompatLocaleController): AppLocaleController
}
