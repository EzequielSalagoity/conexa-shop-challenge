package com.ezequielsalagoity.conexashop.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.ui.components.LoadingContent
import com.ezequielsalagoity.conexashop.ui.components.MessageContent
import com.ezequielsalagoity.conexashop.ui.components.ProductImage
import com.ezequielsalagoity.conexashop.ui.components.formatAsArs
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme

/** Punto de entrada con estado: conecta el ViewModel con la pantalla sin estado. */
@Composable
fun CartRoute(onBack: () -> Unit, modifier: Modifier = Modifier, viewModel: CartViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CartScreen(
        uiState = uiState,
        onBack = onBack,
        onIncrease = viewModel::onIncrease,
        onDecrease = viewModel::onDecrease,
        onRemove = viewModel::onRemove,
        onClearCart = viewModel::onClearCart,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    uiState: CartUiState,
    onBack: () -> Unit,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClearCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado efímero de UI: rememberSaveable mantiene el diálogo abierto al rotar.
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    val hasItems = uiState is CartUiState.Content && uiState.items.isNotEmpty()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.cart_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                actions = {
                    if (hasItems) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = stringResource(R.string.cart_clear)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (uiState is CartUiState.Content && uiState.items.isNotEmpty()) {
                CartSummaryBar(totalUnits = uiState.totalUnits, totalArs = uiState.totalArs.formatAsArs())
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when {
            uiState is CartUiState.Loading -> LoadingContent(modifier = contentModifier)

            uiState is CartUiState.Content && uiState.items.isNotEmpty() -> CartList(
                items = uiState.items,
                onIncrease = onIncrease,
                onDecrease = onDecrease,
                onRemove = onRemove,
                modifier = contentModifier
            )

            else -> MessageContent(message = stringResource(R.string.cart_empty), modifier = contentModifier)
        }
    }

    if (showClearDialog) {
        ClearCartDialog(
            onConfirm = {
                showClearDialog = false
                onClearCart()
            },
            onDismiss = { showClearDialog = false }
        )
    }
}

@Composable
private fun CartList(
    items: List<CartItemUi>,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = items, key = { it.productId }) { item ->
            CartItemRow(
                item = item,
                onIncrease = { onIncrease(item.productId) },
                onDecrease = { onDecrease(item.productId) },
                onRemove = { onRemove(item.productId) }
            )
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemUi,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        // IntrinsicSize.Min hace que la fila mida lo que su contenido más alto: así la columna de la derecha puede
        // ocupar todo el alto y separar el tacho (arriba) del subtotal (abajo).
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(imageUrl = item.imageUrl, modifier = Modifier.size(72.dp), contentPadding = 4.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.cart_unit_price, item.unitPriceArs.formatAsArs()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease) {
                        Icon(
                            painter = painterResource(R.drawable.ic_remove),
                            contentDescription = stringResource(R.string.cart_decrease)
                        )
                    }
                    Text(text = item.quantity.toString(), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onIncrease) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.cart_increase)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = stringResource(R.string.cart_remove),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = item.subtotalArs.formatAsArs(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CartSummaryBar(totalUnits: Int, totalArs: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pluralStringResource(R.plurals.cart_units, totalUnits, totalUnits),
                style = MaterialTheme.typography.bodyLarge
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(text = stringResource(R.string.cart_total), style = MaterialTheme.typography.labelMedium)
                Text(text = totalArs, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ClearCartDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.cart_clear_title)) },
        text = { Text(text = stringResource(R.string.cart_clear_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(text = stringResource(R.string.cart_clear_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.cancel)) }
        }
    )
}

@Preview
@Composable
private fun CartScreenPreview() {
    ConexaShopTheme {
        CartScreen(
            uiState = CartUiState.Content(
                items = listOf(
                    CartItemUi(
                        productId = 1,
                        title = "Fjallraven - Foldsack No. 1 Backpack",
                        imageUrl = "",
                        quantity = 2,
                        unitPriceArs = "180867.75".toBigDecimal(),
                        subtotalArs = "361735.50".toBigDecimal()
                    )
                ),
                totalUnits = 2,
                totalArs = "361735.50".toBigDecimal()
            ),
            onBack = {},
            onIncrease = {},
            onDecrease = {},
            onRemove = {},
            onClearCart = {}
        )
    }
}

@Preview
@Composable
private fun CartScreenEmptyPreview() {
    ConexaShopTheme {
        CartScreen(
            uiState = CartUiState.Content(items = emptyList(), totalUnits = 0, totalArs = "0.00".toBigDecimal()),
            onBack = {},
            onIncrease = {},
            onDecrease = {},
            onRemove = {},
            onClearCart = {}
        )
    }
}
