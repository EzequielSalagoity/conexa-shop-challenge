package com.ezequielsalagoity.conexashop.domain.repository

import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Preferencias de la app. La implementación decide dónde se guarda cada una. */
interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    fun observeLanguage(): Flow<AppLanguage>

    /** No es suspend: AppCompat aplica el idioma en el momento y la UI se recompone con los textos nuevos. */
    fun setLanguage(language: AppLanguage)
}
