package com.ezequielsalagoity.conexashop.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveAppLanguageUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveThemeModeUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.SetAppLanguageUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeThemeMode: ObserveThemeModeUseCase,
    observeAppLanguage: ObserveAppLanguageUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setAppLanguage: SetAppLanguageUseCase
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(observeThemeMode(), observeAppLanguage(), ::SettingsUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsUiState()
        )

    fun onThemeModeSelect(mode: ThemeMode) {
        viewModelScope.launch { setThemeMode(mode) }
    }

    fun onLanguageSelect(language: AppLanguage) {
        setAppLanguage(language)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
