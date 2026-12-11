package com.ezequielsalagoity.conexashop.domain.usecase

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsUseCasesTest {

    private val repository: SettingsRepository = mockk(relaxUnitFun = true)

    @Test
    fun `ObserveThemeMode devuelve el flujo del repositorio`() = runTest {
        every { repository.observeThemeMode() } returns flowOf(ThemeMode.DARK)

        ObserveThemeModeUseCase(repository)().test {
            assertEquals(ThemeMode.DARK, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `SetThemeMode guarda el tema en el repositorio`() = runTest {
        SetThemeModeUseCase(repository)(ThemeMode.LIGHT)

        coVerify { repository.setThemeMode(ThemeMode.LIGHT) }
    }

    @Test
    fun `ObserveAppLanguage devuelve el flujo del repositorio`() = runTest {
        every { repository.observeLanguage() } returns flowOf(AppLanguage.ENGLISH)

        ObserveAppLanguageUseCase(repository)().test {
            assertEquals(AppLanguage.ENGLISH, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `SetAppLanguage cambia el idioma en el repositorio`() {
        SetAppLanguageUseCase(repository)(AppLanguage.SPANISH)

        verify { repository.setLanguage(AppLanguage.SPANISH) }
    }
}
