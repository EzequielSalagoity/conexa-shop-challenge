package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetProductsUseCaseTest {

    private val repository: ProductRepository = mockk()
    private val getProducts = GetProductsUseCase(repository)

    @Test
    fun `devuelve los productos del repositorio`() = runTest {
        val expected = DataResult.Success(listOf(product()))
        coEvery { repository.getProducts() } returns expected

        assertEquals(expected, getProducts())
        coVerify(exactly = 1) { repository.getProducts() }
    }

    @Test
    fun `propaga el error del repositorio`() = runTest {
        coEvery { repository.getProducts() } returns DataResult.Error(DataError.Network)

        assertEquals(DataResult.Error(DataError.Network), getProducts())
    }
}
