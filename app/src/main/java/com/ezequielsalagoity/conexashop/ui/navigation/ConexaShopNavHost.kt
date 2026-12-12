package com.ezequielsalagoity.conexashop.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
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
    // Deslizamiento horizontal en lugar del fade por defecto: al entrar, la pantalla nueva llega desde el final
    // (derecha en LTR) empujando a la anterior; al volver, al revés. Start/End respetan los idiomas RTL.
    NavHost(
        navController = navController,
        startDestination = CatalogDestination,
        modifier = modifier,
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End) }
    ) {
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
