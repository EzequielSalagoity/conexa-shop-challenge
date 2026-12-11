package com.ezequielsalagoity.conexashop.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.ezequielsalagoity.conexashop.R

/**
 * Foto del producto con un placeholder mientras carga y un ícono si falla.
 * Se usa AsyncImage + onState en vez de SubcomposeAsyncImage, que es más lento dentro de una grilla lazy.
 */
@Composable
fun ProductImage(imageUrl: String, modifier: Modifier = Modifier, contentPadding: Dp = 12.dp) {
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
                .padding(contentPadding)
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
