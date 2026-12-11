package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.cash.turbine.turbineScope
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import com.ezequielsalagoity.conexashop.domain.usecase.AddToCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.DecreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.FilterProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCategoriesUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartCountUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import com.ezequielsalagoity.conexashop.domain.usecase.RefreshProductsUseCase
import com.ezequielsalagoity.conexashop.testutil.FakeCartRepository
import com.ezequielsalagoity.conexashop.testutil.FakeProductRepository
import com.ezequielsalagoity.conexashop.testutil.MainDispatcherRule
import com.ezequielsalagoity.conexashop.testutil.product
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val backpack = product(id = 1, title = "Backpack", price = "109.95", category = "men's clothing")
    private val ring = product(id = 2, title = "Silver ring", price = "9.99", category = "jewelery")
    private val monitor = product(id = 3, title = "Monitor", price = "599.00", category = "electronics")

    private val repository = FakeProductRepository(DataResult.Success(listOf(backpack, ring, monitor)))
    private val cartRepository = FakeCartRepository()

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = CatalogViewModel(
        savedStateHandle = savedStateHandle,
        observeProducts = ObserveProductsUseCase(repository),
        refreshProducts = RefreshProductsUseCase(repository),
        getCategories = GetCategoriesUseCase(),
        filterProducts = FilterProductsUseCase(),
        convertPrice = PriceConverter(usdToArsRate = "1645".toBigDecimal()),
        observeCart = ObserveCartUseCase(cartRepository),
        observeCartCount = ObserveCartCountUseCase(cartRepository),
        addToCart = AddToCartUseCase(cartRepository),
        decreaseCartItem = DecreaseCartItemUseCase(cartRepository)
    )

    private fun CatalogUiState.productIds() = (this as CatalogUiState.Success).products.map { it.id }

    @Test
    fun `carga los productos con el precio convertido a ARS y las categorías`() = runTest {
        repository.result = DataResult.Success(listOf(backpack))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            val expected = CatalogUiState.Success(
                products = listOf(
                    ProductItemUi(
                        id = 1,
                        title = "Backpack",
                        imageUrl = "https://fakestoreapi.com/img/1.jpg",
                        priceArs = "180867.75".toBigDecimal()
                    )
                ),
                categories = listOf("men's clothing"),
                selectedCategory = null,
                sort = null,
                hasActiveFilters = false
            )
            assertEquals(expected, awaitItem())
        }
    }

    @Test
    fun `con catálogo guardado, un error de red muestra los productos y avisa`() = runTest {
        repository.cached.value = listOf(backpack, ring)
        repository.result = DataResult.Error(DataError.Network)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            // Los productos guardados se ven enseguida, sin esperar a la API.
            val fromCache = awaitItem() as CatalogUiState.Success
            assertEquals(listOf(1, 2), fromCache.productIds())
            assertEquals(null, fromCache.refreshError)

            val afterFailure = awaitItem() as CatalogUiState.Success
            assertEquals(listOf(1, 2), afterFailure.productIds())
            assertEquals(DataError.Network, afterFailure.refreshError)
        }
    }

    @Test
    fun `un refresh exitoso reemplaza el catálogo guardado`() = runTest {
        repository.cached.value = listOf(backpack)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CatalogUiState.Loading, awaitItem())
            assertEquals(listOf(1), awaitItem().productIds())
            assertEquals(listOf(1, 2, 3), awaitItem().productIds())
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

            repository.result = DataResult.Success(listOf(ring))
            viewModel.onRetry()

            assertEquals(CatalogUiState.Loading, awaitItem())
            assertEquals(listOf(2), awaitItem().productIds())
            assertEquals(2, repository.calls)
        }
    }

    @Test
    fun `elegir una categoría filtra y Todas la resetea`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            assertEquals(listOf(1, 2, 3), awaitItem().productIds())

            viewModel.onCategorySelect("jewelery")
            val filtered = awaitItem() as CatalogUiState.Success
            assertEquals(listOf(2), filtered.productIds())
            assertEquals("jewelery", filtered.selectedCategory)
            assertTrue(filtered.hasActiveFilters)

            viewModel.onCategorySelect(null)
            assertEquals(listOf(1, 2, 3), awaitItem().productIds())
        }
    }

    @Test
    fun `buscar filtra por título mientras se escribe`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onQueryChange("RING")
            // En la app Compose avisa los cambios de estado en cada frame; en un test JVM hay que hacerlo a mano.
            Snapshot.sendApplyNotifications()

            assertEquals(listOf(2), awaitItem().productIds())
            assertEquals("RING", viewModel.query)
        }
    }

    @Test
    fun `ordenar y volver a Destacados`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onSortSelect(ProductSort.PRICE_ASC)
            assertEquals(listOf(2, 1, 3), awaitItem().productIds())

            viewModel.onSortSelect(null)
            assertEquals(listOf(1, 2, 3), awaitItem().productIds())
        }
    }

    @Test
    fun `restaura categoría y orden del SavedStateHandle tras la muerte del proceso`() = runTest {
        val savedState = SavedStateHandle(mapOf("category" to "men's clothing", "sort" to ProductSort.NAME_DESC.name))
        repository.result = DataResult.Success(
            listOf(backpack, product(id = 4, title = "Jacket", category = "men's clothing"), ring)
        )
        val viewModel = createViewModel(savedState)

        viewModel.uiState.test {
            skipItems(1)
            val restored = awaitItem() as CatalogUiState.Success
            assertEquals(listOf(4, 1), restored.productIds())
            assertEquals(ProductSort.NAME_DESC, restored.sort)
        }
    }

    private fun CatalogUiState.quantityOf(id: Int) =
        (this as CatalogUiState.Success).products.first { it.id == id }.quantityInCart

    @Test
    fun `agregar y restar actualiza la cantidad de la tarjeta y el contador`() = runTest {
        val viewModel = createViewModel()

        turbineScope {
            val states = viewModel.uiState.testIn(backgroundScope)
            val count = viewModel.cartCount.testIn(backgroundScope)
            states.skipItems(2)
            assertEquals(0, count.awaitItem())

            viewModel.onAddToCart(1)
            assertEquals(1, states.awaitItem().quantityOf(1))
            assertEquals(1, count.awaitItem())

            viewModel.onAddToCart(1)
            assertEquals(2, states.awaitItem().quantityOf(1))
            assertEquals(2, count.awaitItem())

            viewModel.onDecreaseInCart(1)
            viewModel.onDecreaseInCart(1)
            testScheduler.advanceUntilIdle()
            assertEquals(0, states.expectMostRecentItem().quantityOf(1))
            assertEquals(0, count.expectMostRecentItem())
            assertEquals(emptyList<Any>(), cartRepository.items.value)
        }
    }

    @Test
    fun `sin filtros activos el catálogo vacío no se confunde con una búsqueda sin resultados`() = runTest {
        repository.result = DataResult.Success(emptyList())
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            assertFalse((awaitItem() as CatalogUiState.Success).hasActiveFilters)
        }
    }
}
