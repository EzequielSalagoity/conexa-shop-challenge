package com.ezequielsalagoity.conexashop.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ezequielsalagoity.conexashop.data.local.AppLocaleController
import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * El tema se guarda en DataStore. El idioma lo guarda AppCompat, que no expone un Flow: por eso se refleja en un
 * StateFlow propio. Como el repositorio es singleton, sobrevive a la recreación de la Activity al cambiar el idioma.
 */
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val localeController: AppLocaleController
) : SettingsRepository {

    private val language = MutableStateFlow(AppLanguage.fromTag(localeController.currentLanguageTag()))

    override fun observeThemeMode(): Flow<ThemeMode> = dataStore.data.map { preferences ->
        // Un valor desconocido (por ejemplo, de una versión futura) vuelve a SYSTEM en lugar de romper.
        ThemeMode.entries.firstOrNull { it.name == preferences[THEME_MODE_KEY] } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_MODE_KEY] = mode.name }
    }

    override fun observeLanguage(): Flow<AppLanguage> = language.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        this.language.value = language
        localeController.setLanguageTag(language.tag)
    }

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    }
}
