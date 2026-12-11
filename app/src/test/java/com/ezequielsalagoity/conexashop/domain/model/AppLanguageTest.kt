package com.ezequielsalagoity.conexashop.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun `fromTag reconoce el idioma aunque el tag traiga región`() {
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromTag("es-AR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
    }

    @Test
    fun `fromTag vuelve a SYSTEM con un tag vacío o un idioma no soportado`() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("fr-FR"))
    }
}
