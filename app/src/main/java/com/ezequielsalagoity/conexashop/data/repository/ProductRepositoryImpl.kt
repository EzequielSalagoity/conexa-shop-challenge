package com.ezequielsalagoity.conexashop.data.repository

import com.ezequielsalagoity.conexashop.data.remote.FakeStoreApi
import com.ezequielsalagoity.conexashop.data.remote.dto.toDomain
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Catálogo desde la red. Traduce las excepciones de Retrofit y OkHttp a [DataError].
 * Retrofit ya ejecuta las funciones suspend fuera del hilo principal.
 */
class ProductRepositoryImpl @Inject constructor(private val api: FakeStoreApi) : ProductRepository {

    override suspend fun getProducts(): DataResult<List<Product>> = try {
        DataResult.Success(api.getProducts().map { it.toDomain() })
    } catch (ignored: IOException) {
        DataResult.Error(DataError.Network)
    } catch (e: HttpException) {
        DataResult.Error(DataError.Server(e.code()))
    } catch (ignored: SerializationException) {
        DataResult.Error(DataError.Unknown)
    }
}
