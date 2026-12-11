package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** Observa el idioma elegido en Ajustes. */
class ObserveAppLanguageUseCase @Inject constructor(private val repository: SettingsRepository) {

    operator fun invoke(): Flow<AppLanguage> = repository.observeLanguage()
}
