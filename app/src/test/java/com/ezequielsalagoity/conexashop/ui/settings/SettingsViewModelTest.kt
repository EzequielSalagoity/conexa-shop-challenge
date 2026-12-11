package com.ezequielsalagoity.conexashop.ui.settings

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveAppLanguageUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveThemeModeUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.SetAppLanguageUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.SetThemeModeUseCase
import com.ezequielsalagoity.conexashop.testutil.FakeSettingsRepository
import com.ezequielsalagoity.conexashop.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository(themeMode = ThemeMode.DARK, language = AppLanguage.SPANISH)

    private fun createViewModel() = SettingsViewModel(
        observeThemeMode = ObserveThemeModeUseCase(repository),
        observeAppLanguage = ObserveAppLanguageUseCase(repository),
        setThemeMode = SetThemeModeUseCase(repository),
        setAppLanguage = SetAppLanguageUseCase(repository)
    )

    @Test
    fun `muestra las preferencias guardadas`() = runTest {
        createViewModel().uiState.test {
            assertEquals(SettingsUiState(), awaitItem())
            assertEquals(SettingsUiState(ThemeMode.DARK, AppLanguage.SPANISH), awaitItem())
        }
    }

    @Test
    fun `elegir un tema lo guarda y actualiza el estado`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onThemeModeSelect(ThemeMode.LIGHT)

            assertEquals(ThemeMode.LIGHT, awaitItem().themeMode)
            assertEquals(ThemeMode.LIGHT, repository.themeMode.value)
        }
    }

    @Test
    fun `elegir un idioma lo aplica y actualiza el estado`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onLanguageSelect(AppLanguage.ENGLISH)

            assertEquals(AppLanguage.ENGLISH, awaitItem().language)
            assertEquals(AppLanguage.ENGLISH, repository.language.value)
        }
    }
}
