package com.ezequielsalagoity.conexashop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ezequielsalagoity.conexashop.ui.navigation.ConexaShopNavHost
import com.ezequielsalagoity.conexashop.ui.theme.ConexaShopTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConexaShopTheme {
                ConexaShopNavHost()
            }
        }
    }
}
