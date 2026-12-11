package com.ezequielsalagoity.conexashop.ui.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ezequielsalagoity.conexashop.R

/** Ícono del carrito con la cantidad de unidades. El badge se oculta con el carrito vacío. */
@Composable
fun CartBadgeIcon(count: Int, modifier: Modifier = Modifier) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (count > 0) {
                Badge { Text(text = count.toString()) }
            }
        }
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_shopping_cart),
            contentDescription = stringResource(R.string.cart_title)
        )
    }
}
