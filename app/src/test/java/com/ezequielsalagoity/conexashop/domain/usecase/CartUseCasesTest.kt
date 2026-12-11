package com.ezequielsalagoity.conexashop.domain.usecase

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.domain.repository.CartRepository
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CartUseCasesTest {

    private val repository: CartRepository = mockk(relaxUnitFun = true)

    private fun cartItem(id: Int, quantity: Int) = CartItem(
        productId = id,
        title = "Producto $id",
        imageUrl = "",
        unitPriceUsd = "10".toBigDecimal(),
        quantity = quantity
    )

    @Test
    fun `ObserveCart devuelve el flujo del repositorio`() = runTest {
        val items = listOf(cartItem(1, 2))
        every { repository.observeCart() } returns flowOf(items)

        ObserveCartUseCase(repository)().test {
            assertEquals(items, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `ObserveCartCount suma las cantidades y no repite valores iguales`() = runTest {
        every { repository.observeCart() } returns flowOf(
            emptyList(),
            listOf(cartItem(1, 2), cartItem(2, 3)),
            listOf(cartItem(1, 3), cartItem(2, 2))
        )

        ObserveCartCountUseCase(repository)().test {
            assertEquals(0, awaitItem())
            assertEquals(5, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `AddToCart delega en el repositorio`() = runTest {
        val product = product(id = 7)

        AddToCartUseCase(repository)(product)

        coVerify(exactly = 1) { repository.addProduct(product) }
    }

    @Test
    fun `DecreaseCartItem delega en el repositorio`() = runTest {
        DecreaseCartItemUseCase(repository)(7)

        coVerify(exactly = 1) { repository.decreaseQuantity(7) }
    }

    @Test
    fun `IncreaseCartItem delega en el repositorio`() = runTest {
        IncreaseCartItemUseCase(repository)(7)

        coVerify(exactly = 1) { repository.increaseQuantity(7) }
    }

    @Test
    fun `RemoveFromCart delega en el repositorio`() = runTest {
        RemoveFromCartUseCase(repository)(7)

        coVerify(exactly = 1) { repository.removeProduct(7) }
    }

    @Test
    fun `ClearCart delega en el repositorio`() = runTest {
        ClearCartUseCase(repository)()

        coVerify(exactly = 1) { repository.clear() }
    }
}
