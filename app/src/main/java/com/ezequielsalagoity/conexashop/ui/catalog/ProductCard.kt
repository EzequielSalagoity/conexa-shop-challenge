package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.ezequielsalagoity.conexashop.R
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

/**
 * Foto del producto con un placeholder mientras carga y un ícono si falla.
 * Se usa AsyncImage + onState en vez de SubcomposeAsyncImage, que es más lento dentro de una grilla lazy.
 */
@Composable
private fun ProductImage(imageUrl: String, modifier: Modifier = Modifier) {
    var imageState by remember(imageUrl) { mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            // Las fotos de FakeStore tienen fondo blanco: se mantiene blanco también en modo oscuro.
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onState = { imageState = it },
            modifier = Modifier
                .matchParentSize()
                .padding(12.dp)
        )
        when (imageState) {
            is AsyncImagePainter.State.Success -> Unit
            is AsyncImagePainter.State.Error -> ImageStatusIcon(R.drawable.ic_broken_image)
            else -> ImageStatusIcon(R.drawable.ic_image)
        }
    }
}

@Composable
private fun ImageStatusIcon(@DrawableRes iconRes: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
    }
}
