package com.ezequielsalagoity.conexashop.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

/** Room no conoce BigDecimal: se guarda como texto para no perder precisión (un REAL de SQLite es un double). */
class Converters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal): String = value.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String): BigDecimal = value.toBigDecimal()
}
