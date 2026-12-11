package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Observa el tema elegido en Ajustes. */
class ObserveThemeModeUseCase @Inject constructor(private val repository: SettingsRepository) {

    operator fun invoke(): Flow<ThemeMode> = repository.observeThemeMode()
}
