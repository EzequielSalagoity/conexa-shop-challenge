package com.ezequielsalagoity.conexashop.ui.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ezequielsalagoity.conexashop.R

private const val MAX_BADGE_COUNT = 99

/**
 * Botón del carrito con la cantidad de unidades. El badge se oculta con el carrito vacío y muestra "99+" desde 100,
 * como recomienda Material, para que no crezca de ancho.
 * El BadgedBox envuelve al IconButton (y no al revés) porque el IconButton recorta su contenido al círculo del
 * ripple, y eso cortaba el badge.
 */
@Composable
fun CartButton(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (count > 0) {
                Badge { Text(text = if (count > MAX_BADGE_COUNT) "$MAX_BADGE_COUNT+" else count.toString()) }
            }
        }
    ) {
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(R.drawable.ic_shopping_cart),
                contentDescription = stringResource(R.string.cart_title)
            )
        }
    }
}
