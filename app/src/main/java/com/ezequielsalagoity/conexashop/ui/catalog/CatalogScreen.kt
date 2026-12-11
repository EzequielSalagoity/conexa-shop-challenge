package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import com.ezequielsalagoity.conexashop.ui.components.CartButton
import com.ezequielsalagoity.conexashop.ui.components.ErrorContent
import com.ezequielsalagoity.conexashop.ui.components.LoadingContent
import com.ezequielsalagoity.conexashop.ui.components.MessageContent
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme

/** Punto de entrada con estado: conecta el ViewModel con la pantalla sin estado. */
@Composable
fun CatalogRoute(
    onCartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()
    CatalogScreen(
        uiState = uiState,
        cartCount = cartCount,
        query = viewModel.query,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onSortSelect = viewModel::onSortSelect,
        onAddToCart = viewModel::onAddToCart,
        onDecreaseInCart = viewModel::onDecreaseInCart,
        onRetry = viewModel::onRetry,
        onCartClick = onCartClick,
        onSettingsClick = onSettingsClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    cartCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onSortSelect: (ProductSort?) -> Unit,
    onAddToCart: (Int) -> Unit,
    onDecreaseInCart: (Int) -> Unit,
    onRetry: () -> Unit,
    onCartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Con catálogo guardado y la API caída, se avisa con un snackbar en vez de tapar los productos.
    val refreshError = (uiState as? CatalogUiState.Success)?.refreshError
    val offlineMessage = stringResource(R.string.catalog_offline)
    val retryLabel = stringResource(R.string.retry)
    LaunchedEffect(refreshError) {
        if (refreshError != null) {
            val result = snackbarHostState.showSnackbar(
                message = offlineMessage,
                actionLabel = retryLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) onRetry()
        }
    }
    // Compose no cierra el teclado al tocar afuera: el foco queda en el buscador hasta que algo lo saca.
    // Cualquier toque fuera del buscador (contenido, barra superior o sus íconos) se lo saca.
    val focusManager = LocalFocusManager.current
    // Se leen solo dentro de pointerInput (no en la composición), así que actualizarlos no recompone.
    var searchFieldBounds by remember { mutableStateOf(Rect.Zero) }
    var screenCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Scaffold(
        modifier = modifier
            .onGloballyPositioned { screenCoordinates = it }
            .pointerInput(focusManager) {
                // Pass Initial: se ve el toque antes que los hijos y sin consumirlo, así los botones siguen andando.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val position = screenCoordinates?.localToWindow(down.position) ?: return@awaitEachGesture
                    if (!searchFieldBounds.contains(position)) focusManager.clearFocus()
                }
            },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.app_name)) },
                actions = {
                    if (uiState is CatalogUiState.Success) {
                        SortMenuButton(selectedSort = uiState.sort, onSortSelect = onSortSelect)
                    }
                    CartButton(count = cartCount, onClick = onCartClick, modifier = Modifier.padding(end = 8.dp))
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            CatalogUiState.Loading -> LoadingContent(modifier = contentModifier)

            is CatalogUiState.Error -> ErrorContent(
                message = stringResource(uiState.error.messageRes()),
                onRetry = onRetry,
                modifier = contentModifier
            )

            is CatalogUiState.Success -> CatalogContent(
                uiState = uiState,
                query = query,
                onQueryChange = onQueryChange,
                onCategorySelect = onCategorySelect,
                onAddToCart = onAddToCart,
                onDecreaseInCart = onDecreaseInCart,
                onSearchFieldPositioned = { searchFieldBounds = it },
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun CatalogContent(
    uiState: CatalogUiState.Success,
    query: String,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onAddToCart: (Int) -> Unit,
    onDecreaseInCart: (Int) -> Unit,
    onSearchFieldPositioned: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    // La grilla usa keys: al cambiar la lista, Compose mantiene a la vista el primer producto visible y eso
    // deja el scroll a mitad de camino. Cada cambio de filtro u orden vuelve arriba, para ver la lista desde el
    // principio y en el orden de la API. Se compara contra el último filtro guardado para no volver arriba al rotar.
    val filterKey = "${uiState.selectedCategory}|$query|${uiState.sort}"
    var lastFilterKey by rememberSaveable { mutableStateOf(filterKey) }
    LaunchedEffect(filterKey) {
        if (filterKey != lastFilterKey) {
            lastFilterKey = filterKey
            gridState.scrollToItem(0)
        }
    }
    // El toque afuera lo detecta CatalogScreen (incluye la barra superior); acá solo el scroll de la grilla.
    val focusManager = LocalFocusManager.current
    val clearFocusOnUserScroll = remember(focusManager) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Solo el scroll del usuario: el scrollToItem(0) al filtrar no pasa por acá y no cierra el teclado.
                if (source == NestedScrollSource.UserInput) focusManager.clearFocus()
                return Offset.Zero
            }
        }
    }
    Column(modifier = modifier.fillMaxSize()) {
        SearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .onGloballyPositioned { onSearchFieldPositioned(it.boundsInWindow()) }
        )
        CategoryChips(
            categories = uiState.categories,
            selectedCategory = uiState.selectedCategory,
            onCategorySelect = onCategorySelect,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        when {
            uiState.products.isNotEmpty() -> ProductGrid(
                products = uiState.products,
                gridState = gridState,
                onAddToCart = onAddToCart,
                onDecreaseInCart = onDecreaseInCart,
                modifier = Modifier
                    .weight(1f)
                    .nestedScroll(clearFocusOnUserScroll)
            )

            uiState.hasActiveFilters -> MessageContent(
                message = stringResource(R.string.catalog_no_results),
                modifier = Modifier.weight(1f)
            )

            else -> MessageContent(message = stringResource(R.string.catalog_empty), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<ProductItemUi>,
    gridState: LazyGridState,
    onAddToCart: (Int) -> Unit,
    onDecreaseInCart: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Adaptive: entran tantas columnas de al menos 160 dp como permita el ancho (2 en un teléfono vertical).
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier,
        state = gridState,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onAddToCart = { onAddToCart(product.id) },
                onDecreaseInCart = { onDecreaseInCart(product.id) }
            )
        }
    }
}

private fun DataError.messageRes(): Int = when (this) {
    DataError.Network -> R.string.error_network
    is DataError.Server -> R.string.error_server
    DataError.Unknown -> R.string.error_unknown
}

private val previewProducts = listOf(
    ProductItemUi(1, "Fjallraven - Foldsack No. 1 Backpack", "", "180867.75".toBigDecimal()),
    ProductItemUi(2, "Mens Casual Premium Slim Fit T-Shirts", "", "36677.69".toBigDecimal(), quantityInCart = 2)
)

@Composable
private fun CatalogScreenPreview(uiState: CatalogUiState, query: String = "") {
    ConexaShopTheme {
        CatalogScreen(
            uiState = uiState,
            cartCount = 120,
            query = query,
            onQueryChange = {},
            onCategorySelect = {},
            onSortSelect = {},
            onAddToCart = {},
            onDecreaseInCart = {},
            onRetry = {},
            onCartClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview
@Composable
private fun CatalogScreenSuccessPreview() {
    CatalogScreenPreview(
        CatalogUiState.Success(
            products = previewProducts,
            categories = listOf("electronics", "jewelery", "men's clothing", "women's clothing"),
            selectedCategory = "men's clothing",
            sort = null,
            hasActiveFilters = true
        )
    )
}

@Preview
@Composable
private fun CatalogScreenNoResultsPreview() {
    CatalogScreenPreview(
        uiState = CatalogUiState.Success(
            products = emptyList(),
            categories = listOf("electronics", "jewelery"),
            selectedCategory = null,
            sort = null,
            hasActiveFilters = true
        ),
        query = "zapatillas"
    )
}

@Preview
@Composable
private fun CatalogScreenErrorPreview() {
    CatalogScreenPreview(CatalogUiState.Error(DataError.Network))
}
