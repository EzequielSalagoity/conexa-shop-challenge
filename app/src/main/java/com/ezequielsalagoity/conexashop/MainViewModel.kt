package com.ezequielsalagoity.conexashop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Expone el tema elegido para que MainActivity lo aplique a toda la app.
 * null significa "todavía no se leyó de DataStore": mientras tanto la splash sigue en pantalla.
 * Eagerly porque la splash consulta el valor antes de que Compose empiece a recolectar el Flow.
 */
@HiltViewModel
class MainViewModel @Inject constructor(observeThemeMode: ObserveThemeModeUseCase) : ViewModel() {

    val themeMode: StateFlow<ThemeMode?> = observeThemeMode()
        .stateIn(scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = null)
}
