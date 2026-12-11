package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.ui.components.ErrorContent
import com.ezequielsalagoity.conexashop.ui.components.LoadingContent
import com.ezequielsalagoity.conexashop.ui.components.MessageContent
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme

/** Punto de entrada con estado: conecta el ViewModel con la pantalla sin estado. */
@Composable
fun CatalogRoute(modifier: Modifier = Modifier, viewModel: CatalogViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CatalogScreen(uiState = uiState, onRetry = viewModel::onRetry, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(uiState: CatalogUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(text = stringResource(R.string.app_name)) }) }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            CatalogUiState.Loading -> LoadingContent(modifier = contentModifier)

            is CatalogUiState.Error -> ErrorContent(
                message = stringResource(uiState.error.messageRes()),
                onRetry = onRetry,
                modifier = contentModifier
            )

            is CatalogUiState.Success -> if (uiState.products.isEmpty()) {
                MessageContent(message = stringResource(R.string.catalog_empty), modifier = contentModifier)
            } else {
                ProductGrid(products = uiState.products, modifier = contentModifier)
            }
        }
    }
}

@Composable
private fun ProductGrid(products: List<ProductItemUi>, modifier: Modifier = Modifier) {
    // Adaptive: entran tantas columnas de al menos 160 dp como permita el ancho (2 en un teléfono vertical).
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = products, key = { it.id }) { product ->
            ProductCard(product = product)
        }
    }
}

private fun DataError.messageRes(): Int = when (this) {
    DataError.Network -> R.string.error_network
    is DataError.Server -> R.string.error_server
    DataError.Unknown -> R.string.error_unknown
}

@Preview
@Composable
private fun CatalogScreenSuccessPreview() {
    ConexaShopTheme {
        CatalogScreen(
            uiState = CatalogUiState.Success(
                listOf(
                    ProductItemUi(1, "Fjallraven - Foldsack No. 1 Backpack", "", "180867.75".toBigDecimal()),
                    ProductItemUi(2, "Mens Casual Premium Slim Fit T-Shirts", "", "36677.69".toBigDecimal())
                )
            ),
            onRetry = {}
        )
    }
}

@Preview
@Composable
private fun CatalogScreenErrorPreview() {
    ConexaShopTheme {
        CatalogScreen(uiState = CatalogUiState.Error(DataError.Network), onRetry = {})
    }
}

@Preview
@Composable
private fun CatalogScreenEmptyPreview() {
    ConexaShopTheme {
        CatalogScreen(uiState = CatalogUiState.Success(emptyList()), onRetry = {})
    }
}
