package com.ezequielsalagoity.conexashop.domain.model

/**
 * Resultado de una operación de datos: éxito con el valor o error tipado con [DataError].
 * Se usa en lugar de kotlin.Result porque ese solo admite Throwable como error.
 */
sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>

    data class Error(val error: DataError) : DataResult<Nothing>
}
