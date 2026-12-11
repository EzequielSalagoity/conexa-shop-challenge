package com.ezequielsalagoity.conexashop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ezequielsalagoity.conexashop.ui.cart.CartRoute
import com.ezequielsalagoity.conexashop.ui.catalog.CatalogRoute
import com.ezequielsalagoity.conexashop.ui.settings.SettingsRoute
import kotlinx.serialization.Serializable

/** Destinos type-safe: Navigation Compose los serializa con kotlinx-serialization. */
@Serializable
data object CatalogDestination

@Serializable
data object CartDestination

@Serializable
data object SettingsDestination

@Composable
fun ConexaShopNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = CatalogDestination, modifier = modifier) {
        // dropUnlessResumed ignora toques mientras la pantalla no está activa (por ejemplo, durante la transición).
        // Sin esto, dos toques rápidos en "Volver" hacen dos popBackStack y sacan también el catálogo.
        composable<CatalogDestination> {
            CatalogRoute(
                onCartClick = dropUnlessResumed { navController.navigate(CartDestination) },
                onSettingsClick = dropUnlessResumed { navController.navigate(SettingsDestination) }
            )
        }
        composable<CartDestination> {
            CartRoute(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable<SettingsDestination> {
            SettingsRoute(onBack = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
