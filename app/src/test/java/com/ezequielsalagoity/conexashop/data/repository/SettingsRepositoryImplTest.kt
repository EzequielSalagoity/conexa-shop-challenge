package com.ezequielsalagoity.conexashop.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.ezequielsalagoity.conexashop.data.local.AppLocaleController
import com.ezequielsalagoity.conexashop.domain.model.AppLanguage
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    /** Fake de AppCompat: en un test de JVM no hay Activity ni LocaleManager. */
    private class FakeLocaleController(var tag: String = "") : AppLocaleController {
        override fun currentLanguageTag(): String = tag

        override fun setLanguageTag(tag: String) {
            this.tag = tag
        }
    }

    private val localeController = FakeLocaleController()

    /** DataStore real sobre un archivo temporal: se prueba la persistencia de verdad, sin mocks. */
    private fun createRepository(scope: CoroutineScope) = SettingsRepositoryImpl(
        dataStore = PreferenceDataStoreFactory.create(scope = scope) {
            File(temporaryFolder.root, "settings.preferences_pb")
        },
        localeController = localeController
    )

    @Test
    fun `sin preferencia guardada el tema es SYSTEM`() = runTest {
        val repository = createRepository(backgroundScope)

        assertEquals(ThemeMode.SYSTEM, repository.observeThemeMode().first())
    }

    @Test
    fun `el tema elegido se guarda en DataStore`() = runTest {
        val repository = createRepository(backgroundScope)

        repository.setThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, repository.observeThemeMode().first())
    }

    @Test
    fun `el idioma inicial sale de AppCompat`() = runTest {
        localeController.tag = "es-AR"

        val repository = createRepository(backgroundScope)

        assertEquals(AppLanguage.SPANISH, repository.observeLanguage().first())
    }

    @Test
    fun `cambiar el idioma lo aplica en AppCompat y actualiza el flujo`() = runTest {
        val repository = createRepository(backgroundScope)

        repository.setLanguage(AppLanguage.ENGLISH)

        assertEquals("en", localeController.tag)
        assertEquals(AppLanguage.ENGLISH, repository.observeLanguage().first())
    }

    @Test
    fun `volver al idioma del sistema limpia el idioma de AppCompat`() = runTest {
        localeController.tag = "es"
        val repository = createRepository(backgroundScope)

        repository.setLanguage(AppLanguage.SYSTEM)

        assertEquals("", localeController.tag)
        assertEquals(AppLanguage.SYSTEM, repository.observeLanguage().first())
    }
}
