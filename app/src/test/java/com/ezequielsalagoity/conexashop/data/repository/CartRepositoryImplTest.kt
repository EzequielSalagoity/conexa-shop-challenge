package com.ezequielsalagoity.conexashop.data.repository

import app.cash.turbine.test
import com.ezequielsalagoity.conexashop.data.local.CartDao
import com.ezequielsalagoity.conexashop.data.local.CartItemEntity
import com.ezequielsalagoity.conexashop.domain.model.CartItem
import com.ezequielsalagoity.conexashop.testutil.product
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CartRepositoryImplTest {

    private val dao: CartDao = mockk(relaxUnitFun = true)
    private val repository = CartRepositoryImpl(dao)

    @Test
    fun `mapea las filas de Room a items de dominio`() = runTest {
        every { dao.observeAll() } returns flowOf(
            listOf(CartItemEntity(1, "Backpack", "img", "109.95".toBigDecimal(), quantity = 2, addedAt = 0L))
        )

        repository.observeCart().test {
            assertEquals(listOf(CartItem(1, "Backpack", "img", "109.95".toBigDecimal(), quantity = 2)), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `agregar guarda una copia del producto con cantidad 1`() = runTest {
        repository.addProduct(product(id = 1, title = "Backpack", price = "109.95"))

        coVerify {
            dao.addOrIncrement(
                match {
                    it.productId == 1 &&
                        it.title == "Backpack" &&
                        it.unitPriceUsd == "109.95".toBigDecimal() &&
                        it.quantity == 1
                }
            )
        }
    }

    @Test
    fun `restar delega en el DAO`() = runTest {
        repository.decreaseQuantity(1)

        coVerify { dao.decrementOrDelete(1) }
    }

    @Test
    fun `sumar, quitar y vaciar delegan en el DAO`() = runTest {
        // increment devuelve las filas actualizadas (Int): relaxUnitFun solo cubre funciones que devuelven Unit.
        coEvery { dao.increment(1) } returns 1

        repository.increaseQuantity(1)
        repository.removeProduct(2)
        repository.clear()

        coVerify {
            dao.increment(1)
            dao.delete(2)
            dao.deleteAll()
        }
    }
}
