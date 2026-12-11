package com.ezequielsalagoity.conexashop

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ezequielsalagoity.conexashop.domain.model.ThemeMode
import com.ezequielsalagoity.conexashop.ui.navigation.ConexaShopNavHost
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme
import dagger.hilt.android.AndroidEntryPoint

/** AppCompatActivity (y no ComponentActivity) porque el idioma por app de AppCompat la necesita para aplicarse. */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Antes de super.onCreate: cambia del tema de arranque al de la app al terminar la splash.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // La splash se queda hasta tener el tema guardado, así el primer frame ya sale con el tema correcto.
        splashScreen.setKeepOnScreenCondition { viewModel.themeMode.value == null }
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            // Sin tema todavía no se dibuja nada: la splash está tapando la pantalla.
            val mode = themeMode ?: return@setContent
            val darkTheme = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Los íconos de las barras del sistema siguen al tema de la app, no al del dispositivo.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                )
                onDispose {}
            }
            ConexaShopTheme(darkTheme = darkTheme) {
                ConexaShopNavHost()
            }
        }
    }
}
