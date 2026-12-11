package com.ezequielsalagoity.conexashop.domain.model

/**
 * Idioma de la app elegido en Ajustes. [tag] es el código BCP 47; vacío significa "usar el idioma del sistema".
 * El dominio no conoce Locale ni AppCompat: solo el código, que la capa data traduce a la API de Android.
 */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    SPANISH("es"),
    ENGLISH("en");

    companion object {
        /** Busca por el idioma del tag ("es-AR" → SPANISH). Un idioma no soportado vuelve a [SYSTEM]. */
        fun fromTag(tag: String): AppLanguage {
            val language = tag.substringBefore('-')
            return entries.firstOrNull { it != SYSTEM && it.tag == language } ?: SYSTEM
        }
    }
}
