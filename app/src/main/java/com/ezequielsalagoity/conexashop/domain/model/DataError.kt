package com.ezequielsalagoity.conexashop.domain.model

/** Errores que el repositorio le informa a las capas superiores, sin detalles de Retrofit ni OkHttp. */
sealed interface DataError {
    /** Sin conexión, timeout o falla de DNS. */
    data object Network : DataError

    /** El servidor respondió con un código HTTP de error. */
    data class Server(val code: Int) : DataError

    /** Respuesta inesperada, por ejemplo un JSON que no se pudo leer. */
    data object Unknown : DataError
}
