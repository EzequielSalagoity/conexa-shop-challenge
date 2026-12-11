package com.ezequielsalagoity.conexashop.domain.usecase

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Convierte precios de USD a ARS con una cotización fija.
 * Redondea a 2 decimales con HALF_EVEN (redondeo bancario) para no acumular sesgo.
 */
class PriceConverter(private val usdToArsRate: BigDecimal) {

    operator fun invoke(priceUsd: BigDecimal): BigDecimal =
        priceUsd.multiply(usdToArsRate).setScale(ARS_SCALE, RoundingMode.HALF_EVEN)

    private companion object {
        const val ARS_SCALE = 2
    }
}
