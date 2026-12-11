package com.ezequielsalagoity.conexashop.ui.cart

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.usecase.AddToCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ClearCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.DecreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCartSummaryUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.IncreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import com.ezequielsalagoity.conexashop.domain.usecase.RemoveFromCartUseCase
import com.ezequielsalagoity.conexashop.testutil.FakeCartRepository
import com.ezequielsalagoity.conexashop.testutil.MainDispatcherRule
import com.ezequielsalagoity.conexashop.testutil.product
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cartRepository = FakeCartRepository()

    private fun createViewModel() = CartViewModel(
        observeCart = ObserveCartUseCase(cartRepository),
        getCartSummary = GetCartSummaryUseCase(PriceConverter(usdToArsRate = "1645".toBigDecimal())),
        increaseCartItem = IncreaseCartItemUseCase(cartRepository),
        decreaseCartItem = DecreaseCartItemUseCase(cartRepository),
        removeFromCart = RemoveFromCartUseCase(cartRepository),
        clearCart = ClearCartUseCase(cartRepository)
    )

    private suspend fun givenCart() {
        val add = AddToCartUseCase(cartRepository)
        add(product(id = 1, title = "Backpack", price = "109.95"))
        add(product(id = 1, title = "Backpack", price = "109.95"))
        add(product(id = 2, title = "Ring", price = "9.99"))
    }

    private fun CartUiState.content() = this as CartUiState.Content

    @Test
    fun `muestra los productos con subtotales y totales en ARS`() = runTest {
        givenCart()
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CartUiState.Loading, awaitItem())
            val content = awaitItem().content()
            assertEquals(listOf(1, 2), content.items.map { it.productId })
            assertEquals("361735.50".toBigDecimal(), content.items[0].subtotalArs)
            assertEquals(3, content.totalUnits)
            assertEquals("378169.05".toBigDecimal(), content.totalArs)
        }
    }

    @Test
    fun `sumar, restar y quitar actualizan los totales en vivo`() = runTest {
        givenCart()
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onIncrease(2)
            assertEquals(4, awaitItem().content().totalUnits)

            viewModel.onDecrease(1)
            assertEquals(3, awaitItem().content().totalUnits)

            viewModel.onRemove(1)
            val content = awaitItem().content()
            assertEquals(listOf(2), content.items.map { it.productId })
            assertEquals("32867.10".toBigDecimal(), content.totalArs)
        }
    }

    @Test
    fun `vaciar deja el carrito vacío`() = runTest {
        givenCart()
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(2)

            viewModel.onClearCart()

            val content = awaitItem().content()
            assertEquals(emptyList<CartItemUi>(), content.items)
            assertEquals(0, content.totalUnits)
        }
    }
}
