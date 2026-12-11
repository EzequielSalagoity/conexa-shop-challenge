package com.ezequielsalagoity.conexashop.data.local

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import javax.inject.Inject

/**
 * Envuelve la API estática de AppCompat para poder reemplazarla por un fake en los tests del repositorio.
 * AppCompat guarda el idioma por su cuenta: en Android 13+ lo maneja el sistema (y aparece en los ajustes del
 * dispositivo) y en versiones anteriores lo persiste el servicio autoStoreLocales declarado en el manifest.
 */
interface AppLocaleController {
    /** Código BCP 47 del idioma elegido para la app, o vacío si sigue al sistema. */
    fun currentLanguageTag(): String

    fun setLanguageTag(tag: String)
}

class AppCompatLocaleController @Inject constructor() : AppLocaleController {
    override fun currentLanguageTag(): String =
        AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag().orEmpty()

    override fun setLanguageTag(tag: String) {
        // Una lista vacía significa "usar el idioma del sistema".
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}
