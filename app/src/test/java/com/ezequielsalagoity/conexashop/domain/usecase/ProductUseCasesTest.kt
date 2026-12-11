package com.ezequielsalagoity.conexashop.domain.usecase

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.repository.ProductRepository
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductUseCasesTest {

    private val repository: ProductRepository = mockk()

    @Test
    fun `ObserveProducts devuelve el flujo del repositorio`() = runTest {
        val products = listOf(product())
        every { repository.observeProducts() } returns flowOf(products)

        ObserveProductsUseCase(repository)().test {
            assertEquals(products, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `RefreshProducts delega y propaga el resultado`() = runTest {
        coEvery { repository.refresh() } returns DataResult.Error(DataError.Network)

        assertEquals(DataResult.Error(DataError.Network), RefreshProductsUseCase(repository)())
        coVerify(exactly = 1) { repository.refresh() }
    }
}
