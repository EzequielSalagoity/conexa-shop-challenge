package com.ezequielsalagoity.conexashop

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.util.DebugLogger
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt: genera el contenedor de dependencias de toda la app.
 * También configura el ImageLoader global de Coil.
 */
@HiltAndroidApp
class ConexaShopApplication :
    Application(),
    SingletonImageLoader.Factory {

    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .apply {
            // En debug, Coil escribe en Logcat (tag "ImageLoader") el resultado de cada imagen.
            if (BuildConfig.DEBUG) logger(DebugLogger())
        }
        .build()
}
