package com.ezequielsalagoity.conexashop.data.repository

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.data.local.ProductDao
import com.ezequielsalagoity.conexashop.data.local.ProductEntity
import com.ezequielsalagoity.conexashop.data.remote.FakeStoreApi
import com.ezequielsalagoity.conexashop.data.remote.dto.ProductDto
import com.ezequielsalagoity.conexashop.data.remote.dto.RatingDto
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ProductRepositoryImplTest {

    private val api: FakeStoreApi = mockk()
    private val dao: ProductDao = mockk(relaxUnitFun = true)
    private val repository = ProductRepositoryImpl(api, dao)

    private fun dto(id: Int, title: String, price: Double) = ProductDto(
        id = id,
        title = title,
        price = price,
        description = "",
        category = "men's clothing",
        image = "https://fakestoreapi.com/img/$id.jpg",
        rating = RatingDto(rate = 3.9, count = 120)
    )

    @Test
    fun `observa la caché y la mapea a dominio`() = runTest {
        every { dao.observeAll() } returns flowOf(
            listOf(
                ProductEntity(
                    1,
                    "Backpack",
                    "109.95".toBigDecimal(),
                    "men's clothing",
                    "https://fakestoreapi.com/img/1.jpg",
                    0
                )
            )
        )

        repository.observeProducts().test {
            assertEquals(
                listOf(product(id = 1, title = "Backpack", price = "109.95", category = "men's clothing")),
                awaitItem()
            )
            awaitComplete()
        }
    }

    @Test
    fun `refresh guarda el catálogo en Room conservando el orden de la API`() = runTest {
        coEvery { api.getProducts() } returns listOf(dto(5, "Ring", 9.99), dto(1, "Backpack", 109.95))

        assertEquals(DataResult.Success(Unit), repository.refresh())
        coVerify {
            dao.replaceAll(
                listOf(
                    ProductEntity(
                        5,
                        "Ring",
                        "9.99".toBigDecimal(),
                        "men's clothing",
                        "https://fakestoreapi.com/img/5.jpg",
                        0
                    ),
                    ProductEntity(
                        1,
                        "Backpack",
                        "109.95".toBigDecimal(),
                        "men's clothing",
                        "https://fakestoreapi.com/img/1.jpg",
                        1
                    )
                )
            )
        }
    }

    @Test
    fun `sin conexión devuelve error de red y no toca la caché`() = runTest {
        coEvery { api.getProducts() } throws IOException("sin conexión")

        assertEquals(DataResult.Error(DataError.Network), repository.refresh())
        coVerify(exactly = 0) { dao.replaceAll(any()) }
    }

    @Test
    fun `un HTTP de error devuelve error de servidor con el código`() = runTest {
        coEvery { api.getProducts() } throws HttpException(Response.error<Any>(503, "".toResponseBody()))

        assertEquals(DataResult.Error(DataError.Server(503)), repository.refresh())
    }

    @Test
    fun `un JSON inválido devuelve error desconocido`() = runTest {
        coEvery { api.getProducts() } throws SerializationException("JSON inválido")

        assertEquals(DataResult.Error(DataError.Unknown), repository.refresh())
    }
}
