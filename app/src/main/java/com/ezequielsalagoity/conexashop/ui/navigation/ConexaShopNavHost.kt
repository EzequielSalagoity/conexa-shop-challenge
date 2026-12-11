package com.ezequielsalagoity.conexashop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ezequielsalagoity.conexashop.ui.cart.CartRoute
import com.ezequielsalagoity.conexashop.ui.catalog.CatalogRoute
import kotlinx.serialization.Serializable

/** Destinos type-safe: Navigation Compose los serializa con kotlinx-serialization. */
@Serializable
data object CatalogDestination

@Serializable
data object CartDestination

@Composable
fun ConexaShopNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = CatalogDestination, modifier = modifier) {
        composable<CatalogDestination> {
            CatalogRoute(onCartClick = { navController.navigate(CartDestination) { launchSingleTop = true } })
        }
        composable<CartDestination> {
            CartRoute(onBack = { navController.popBackStack() })
        }
    }
}
