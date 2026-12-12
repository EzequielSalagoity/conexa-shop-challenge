package com.ezequielsalagoity.conexashop.ui.catalog

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.ui.components.formatAsArs
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests de UI de la pantalla sin estado: se le pasa un UiState y se verifica qué muestra y qué callbacks dispara.
 * Corren en la JVM con Robolectric, sin emulador ni ViewModel.
 */
@RunWith(AndroidJUnit4::class)
class CatalogScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val backpack = ProductItemUi(1, "Backpack", "", "180867.75".toBigDecimal())
    private val ring = ProductItemUi(2, "Silver ring", "", "16433.55".toBigDecimal(), quantityInCart = 3)

    private fun string(@StringRes id: Int): String = ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun success(
        products: List<ProductItemUi> = listOf(backpack, ring),
        hasActiveFilters: Boolean = false,
        refreshError: DataError? = null
    ) = CatalogUiState.Success(
        products = products,
        categories = listOf("jewelery"),
        selectedCategory = null,
        sort = null,
        hasActiveFilters = hasActiveFilters,
        refreshError = refreshError
    )

    private fun setScreen(
        uiState: CatalogUiState,
        onAddToCart: (Int) -> Unit = {},
        onDecreaseInCart: (Int) -> Unit = {},
        onRetry: () -> Unit = {}
    ) {
        composeRule.setContent {
            ConexaShopTheme {
                CatalogScreen(
                    uiState = uiState,
                    cartCount = 0,
                    query = "",
                    onQueryChange = {},
                    onCategorySelect = {},
                    onSortSelect = {},
                    onAddToCart = onAddToCart,
                    onDecreaseInCart = onDecreaseInCart,
                    onRetry = onRetry,
                    onCartClick = {},
                    onSettingsClick = {}
                )
            }
        }
    }

    @Test
    fun `mientras carga muestra el indicador de progreso`() {
        setScreen(CatalogUiState.Loading)

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun `con error de red muestra el mensaje y Reintentar vuelve a cargar`() {
        var retries = 0
        setScreen(CatalogUiState.Error(DataError.Network), onRetry = { retries++ })

        composeRule.onNodeWithText(string(R.string.error_network)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `con productos muestra título y precio en pesos`() {
        setScreen(success())

        composeRule.onNodeWithText("Backpack").assertIsDisplayed()
        composeRule.onNodeWithText(backpack.priceArs.formatAsArs()).assertIsDisplayed()
        composeRule.onNodeWithText("Silver ring").assertIsDisplayed()
    }

    @Test
    fun `Agregar en un producto fuera del carrito avisa su id`() {
        val added = mutableListOf<Int>()
        setScreen(success(products = listOf(backpack)), onAddToCart = { added += it })

        composeRule.onNodeWithText(string(R.string.cart_add)).performClick()

        assertEquals(listOf(1), added)
    }

    @Test
    fun `un producto en el carrito muestra el contador y sus botones`() {
        val added = mutableListOf<Int>()
        val decreased = mutableListOf<Int>()
        setScreen(
            success(products = listOf(ring)),
            onAddToCart = { added += it },
            onDecreaseInCart = { decreased += it }
        )

        composeRule.onNodeWithText("3").assertIsDisplayed()
        composeRule.onNodeWithContentDescription(string(R.string.cart_increase)).performClick()
        composeRule.onNodeWithContentDescription(string(R.string.cart_decrease)).performClick()

        assertEquals(listOf(2), added)
        assertEquals(listOf(2), decreased)
    }

    @Test
    fun `sin resultados para los filtros muestra el mensaje de búsqueda vacía`() {
        setScreen(success(products = emptyList(), hasActiveFilters = true))

        composeRule.onNodeWithText(string(R.string.catalog_no_results)).assertIsDisplayed()
    }

    @Test
    fun `tocar fuera del buscador le quita el foco y cierra el teclado`() {
        setScreen(success())
        val searchField = composeRule.onNode(hasSetTextAction())

        searchField.performClick()
        searchField.assertIsFocused()

        composeRule.onNodeWithText("Backpack").performClick()

        searchField.assertIsNotFocused()
    }

    @Test
    fun `tocar un ícono de la barra superior le quita el foco al buscador`() {
        setScreen(success())
        val searchField = composeRule.onNode(hasSetTextAction())
        searchField.performClick()
        searchField.assertIsFocused()

        composeRule.onNodeWithContentDescription(string(R.string.settings_title)).performClick()

        searchField.assertIsNotFocused()
    }

    @Test
    fun `scrollear la grilla le quita el foco al buscador`() {
        val manyProducts = (1..20).map { ProductItemUi(it, "Product $it", "", "1000".toBigDecimal()) }
        setScreen(success(products = manyProducts))
        val searchField = composeRule.onNode(hasSetTextAction())
        searchField.performClick()
        searchField.assertIsFocused()

        composeRule.onNodeWithText("Product 1").performTouchInput { swipeUp() }

        searchField.assertIsNotFocused()
    }

    @Test
    fun `si falla el refresh con catálogo guardado avisa con un snackbar`() {
        setScreen(success(refreshError = DataError.Network))

        composeRule.onNodeWithText(string(R.string.catalog_offline)).assertIsDisplayed()
        composeRule.onNodeWithText("Backpack").assertIsDisplayed()
    }
}
