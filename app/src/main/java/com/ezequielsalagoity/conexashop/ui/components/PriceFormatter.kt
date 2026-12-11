package com.ezequielsalagoity.conexashop.ui.components

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val arsLocale: Locale = Locale.forLanguageTag("es-AR")

/** Formatea un importe en pesos con el formato argentino, por ejemplo "$ 1.234,56". */
fun BigDecimal.formatAsArs(): String = NumberFormat.getCurrencyInstance(arsLocale).format(this)
