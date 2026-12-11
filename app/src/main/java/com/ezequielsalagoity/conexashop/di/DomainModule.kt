package com.ezequielsalagoity.conexashop.di

import com.ezequielsalagoity.conexashop.BuildConfig
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    /** La cotización vive en BuildConfig; el dominio la recibe por constructor y no conoce Android. */
    @Provides
    @Singleton
    fun providePriceConverter(): PriceConverter = PriceConverter(BuildConfig.USD_TO_ARS_RATE.toBigDecimal())
}
