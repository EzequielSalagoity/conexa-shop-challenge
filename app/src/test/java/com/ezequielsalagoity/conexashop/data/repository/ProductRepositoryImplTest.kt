package com.ezequielsalagoity.conexashop.data.repository

import com.ezequielsalagoity.conexashop.data.remote.FakeStoreApi
import com.ezequielsalagoity.conexashop.data.remote.dto.ProductDto
import com.ezequielsalagoity.conexashop.data.remote.dto.RatingDto
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ProductRepositoryImplTest {

    private val api: FakeStoreApi = mockk()
    private val repository = ProductRepositoryImpl(api)

    @Test
    fun `mapea los DTOs a productos de dominio`() = runTest {
        coEvery { api.getProducts() } returns listOf(
            ProductDto(
                id = 1,
                title = "Backpack",
                price = 109.95,
                description = "Bolso",
                category = "men's clothing",
                image = "https://fakestoreapi.com/img/1.jpg",
                rating = RatingDto(rate = 3.9, count = 120)
            )
        )

        val expected = product(id = 1, title = "Backpack", price = "109.95", category = "men's clothing")
        assertEquals(DataResult.Success(listOf(expected)), repository.getProducts())
    }

    @Test
    fun `sin conexión devuelve error de red`() = runTest {
        coEvery { api.getProducts() } throws IOException("sin conexión")

        assertEquals(DataResult.Error(DataError.Network), repository.getProducts())
    }

    @Test
    fun `un HTTP de error devuelve error de servidor con el código`() = runTest {
        coEvery { api.getProducts() } throws HttpException(Response.error<Any>(503, "".toResponseBody()))

        assertEquals(DataResult.Error(DataError.Server(503)), repository.getProducts())
    }

    @Test
    fun `un JSON inválido devuelve error desconocido`() = runTest {
        coEvery { api.getProducts() } throws SerializationException("JSON inválido")

        assertEquals(DataResult.Error(DataError.Unknown), repository.getProducts())
    }
}
