package com.ezequielsalagoity.conexashop.testutil

import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Repositorio en memoria: guarda las preferencias en StateFlows. */
class FakeSettingsRepository(themeMode: ThemeMode = ThemeMode.SYSTEM, language: AppLanguage = AppLanguage.SYSTEM) :
    SettingsRepository {
    val themeMode = MutableStateFlow(themeMode)
    val language = MutableStateFlow(language)

    override fun observeThemeMode(): Flow<ThemeMode> = themeMode

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }

    override fun observeLanguage(): Flow<AppLanguage> = language

    override fun setLanguage(language: AppLanguage) {
        this.language.value = language
    }
}
