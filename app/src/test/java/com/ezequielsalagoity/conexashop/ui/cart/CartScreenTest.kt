package com.ezequielsalagoity.conexashop.ui.cart

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.ui.components.formatAsArs
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    private val backpack = CartItemUi(
        productId = 1,
        title = "Backpack",
        imageUrl = "",
        quantity = 3,
        unitPriceArs = "180867.75".toBigDecimal(),
        subtotalArs = "542603.25".toBigDecimal()
    )

    private val content = CartUiState.Content(items = listOf(backpack), totalUnits = 3, totalArs = backpack.subtotalArs)

    private fun string(@StringRes id: Int): String = context.getString(id)

    private fun setScreen(uiState: CartUiState, onRemove: (Int) -> Unit = {}, onClearCart: () -> Unit = {}) {
        composeRule.setContent {
            ConexaShopTheme {
                CartScreen(
                    uiState = uiState,
                    onBack = {},
                    onIncrease = {},
                    onDecrease = {},
                    onRemove = onRemove,
                    onClearCart = onClearCart
                )
            }
        }
    }

    @Test
    fun `carrito vacío muestra el mensaje y no ofrece vaciar`() {
        setScreen(CartUiState.Content(items = emptyList(), totalUnits = 0, totalArs = "0".toBigDecimal()))

        composeRule.onNodeWithText(string(R.string.cart_empty)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(string(R.string.cart_clear)).assertDoesNotExist()
    }

    @Test
    fun `con productos muestra la cantidad de unidades y el total`() {
        setScreen(content)

        composeRule.onNodeWithText("Backpack").assertIsDisplayed()
        composeRule.onNodeWithText(context.resources.getQuantityString(R.plurals.cart_units, 3, 3)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.cart_total)).assertIsDisplayed()
        // El importe aparece dos veces: subtotal de la fila y total de la barra inferior.
        composeRule.onAllNodesWithText(content.totalArs.formatAsArs()).assertCountEquals(2)
    }

    @Test
    fun `el tacho de un producto avisa su id`() {
        val removed = mutableListOf<Int>()
        setScreen(content, onRemove = { removed += it })

        composeRule.onNodeWithContentDescription(string(R.string.cart_remove)).performClick()

        assertEquals(listOf(1), removed)
    }

    @Test
    fun `vaciar pide confirmación y confirmar vacía el carrito`() {
        var clears = 0
        setScreen(content, onClearCart = { clears++ })

        composeRule.onNodeWithContentDescription(string(R.string.cart_clear)).performClick()
        composeRule.onNodeWithText(string(R.string.cart_clear_title)).assertIsDisplayed()
        assertEquals(0, clears)

        composeRule.onNodeWithText(string(R.string.cart_clear_confirm)).performClick()

        assertEquals(1, clears)
        composeRule.onNodeWithText(string(R.string.cart_clear_title)).assertDoesNotExist()
    }

    @Test
    fun `cancelar el diálogo no vacía el carrito`() {
        var clears = 0
        setScreen(content, onClearCart = { clears++ })

        composeRule.onNodeWithContentDescription(string(R.string.cart_clear)).performClick()
        composeRule.onNodeWithText(string(R.string.cancel)).performClick()

        assertEquals(0, clears)
        composeRule.onNodeWithText(string(R.string.cart_clear_title)).assertDoesNotExist()
    }
}
