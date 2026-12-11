package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ezequielsalagoity.conexashop.R
import com.ezequielsalagoity.conexashop.ui.components.ProductImage
import com.ezequielsalagoity.conexashop.ui.components.formatAsArs

@Composable
fun ProductCard(
    product: ProductItemUi,
    onAddToCart: () -> Unit,
    onDecreaseInCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        ProductImage(imageUrl = product.imageUrl)
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = product.title,
                style = MaterialTheme.typography.bodyMedium,
                // Siempre 2 líneas: un título corto reserva el mismo alto y todas las tarjetas quedan iguales.
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.priceArs.formatAsArs(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            CartControls(
                quantity = product.quantityInCart,
                onAdd = onAddToCart,
                onDecrease = onDecreaseInCart,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Sin unidades muestra "Agregar"; con unidades, el contador − n +.
 * Alto fijo para que todas las tarjetas midan lo mismo en los dos casos.
 */
@Composable
private fun CartControls(quantity: Int, onAdd: () -> Unit, onDecrease: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(48.dp), contentAlignment = Alignment.Center) {
        if (quantity == 0) {
            FilledTonalButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.cart_add))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDecrease) {
                    Icon(
                        painter = painterResource(R.drawable.ic_remove),
                        contentDescription = stringResource(R.string.cart_decrease)
                    )
                }
                Text(text = quantity.toString(), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onAdd) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.cart_increase)
                    )
                }
            }
        }
    }
}
