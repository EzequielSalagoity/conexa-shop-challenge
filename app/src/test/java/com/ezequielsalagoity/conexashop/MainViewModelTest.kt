package com.ezequielsalagoity.conexashop

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveThemeModeUseCase
import com.ezequielsalagoity.conexashop.testutil.FakeSettingsRepository
import com.ezequielsalagoity.conexashop.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository()

    @Test
    fun `expone el tema elegido y sus cambios`() = runTest {
        val viewModel = MainViewModel(ObserveThemeModeUseCase(repository))

        viewModel.themeMode.test {
            assertEquals(ThemeMode.SYSTEM, awaitItem())

            repository.themeMode.value = ThemeMode.DARK

            assertEquals(ThemeMode.DARK, awaitItem())
        }
    }
}
