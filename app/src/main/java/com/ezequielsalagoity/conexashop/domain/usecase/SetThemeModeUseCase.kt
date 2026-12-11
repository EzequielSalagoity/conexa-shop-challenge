package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import javax.inject.Inject

/** Guarda el tema elegido en Ajustes. */
class SetThemeModeUseCase @Inject constructor(private val repository: SettingsRepository) {

    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
