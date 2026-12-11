package com.ezequielsalagoity.conexashop.ui.settings

import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode

/** Estado de la pantalla Ajustes. Los valores por defecto se ven solo hasta que DataStore emite. */
data class SettingsUiState(val themeMode: ThemeMode = ThemeMode.SYSTEM, val language: AppLanguage = AppLanguage.SYSTEM)
