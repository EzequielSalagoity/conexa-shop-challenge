package com.ezequielsalagoity.conexashop.data.repository

import com.ezequielsalagoity.conexashop.data.local.ProductDao
import com.ezequielsalagoity.conexashop.data.remote.FakeStoreApi
import com.ezequielsalagoity.conexashop.data.remote.dto.toDomain
import com.ezequielsalagoity.conexashop.data.remote.dto.toEntity
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Catálogo offline-first: Room es la fuente de verdad y la API solo la actualiza.
 * Traduce las excepciones de Retrofit y OkHttp a [DataError].
 */
class ProductRepositoryImpl @Inject constructor(private val api: FakeStoreApi, private val dao: ProductDao) :
    ProductRepository {

    override fun observeProducts(): Flow<List<Product>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun refresh(): DataResult<Unit> = try {
        val products = api.getProducts().mapIndexed { index, dto -> dto.toEntity(position = index) }
        dao.replaceAll(products)
        DataResult.Success(Unit)
    } catch (ignored: IOException) {
        DataResult.Error(DataError.Network)
    } catch (e: HttpException) {
        DataResult.Error(DataError.Server(e.code()))
    } catch (ignored: SerializationException) {
        DataResult.Error(DataError.Unknown)
    }
}
