package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import javax.inject.Inject

/** Cambia el idioma de la app. Android recrea la pantalla con los textos nuevos. */
class SetAppLanguageUseCase @Inject constructor(private val repository: SettingsRepository) {

    operator fun invoke(language: AppLanguage) = repository.setLanguage(language)
}
