package com.ezequielsalagoity.conexashop.ui.catalog

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.usecase.GetProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import com.ezequielsalagoity.conexashop.testutil.FakeProductRepository
import com.ezequielsalagoity.conexashop.testutil.MainDispatcherRule
import com.ezequielsalagoity.conexashop.testutil.product
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    private fun createViewModel() = CatalogViewModel(
        getProducts = GetProductsUseCase(repository),
        convertPrice = PriceConverter(usdToArsRate = "1645".toBigDecimal())
    )

    @Test
    fun `carga los productos con el precio convertido a ARS`() = runTest {
        repository.result = DataResult.Success(listOf(product(id = 1, title = "Backpack", price = "109.95")))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            val expected = ProductItemUi(
                id = 1,
                title = "Backpack",
                imageUrl = "https://fakestoreapi.com/img/1.jpg",
                priceArs = "180867.75".toBigDecimal()
            )
            assertEquals(CatalogUiState.Success(listOf(expected)), awaitItem())
        }
    }

    @Test
    fun `no carga hasta que la UI se suscribe`() = runTest {
        createViewModel()
        testScheduler.advanceUntilIdle()

        assertEquals(0, repository.calls)
    }

    @Test
    fun `un error del repositorio se muestra como estado de error`() = runTest {
        repository.result = DataResult.Error(DataError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            assertEquals(CatalogUiState.Error(DataError.Network), awaitItem())
        }
    }

    @Test
    fun `reintentar después de un error vuelve a cargar`() = runTest {
        repository.result = DataResult.Error(DataError.Server(503))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            assertEquals(CatalogUiState.Error(DataError.Server(503)), awaitItem())

            repository.result = DataResult.Success(emptyList())
            viewModel.onRetry()

            assertEquals(CatalogUiState.Loading, awaitItem())
            assertEquals(CatalogUiState.Success(emptyList()), awaitItem())
            assertEquals(2, repository.calls)
        }
    }
}
