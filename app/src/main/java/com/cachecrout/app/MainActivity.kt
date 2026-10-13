package com.cachecrout.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.cachecrout.app.navigation.AppRoot
import com.cachecrout.app.ui.theme.CacheCroutTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Unique activité de l'app (architecture « single-activity » + Navigation Compose).
 *
 * PÉDAGO : l'ordre est important.
 *  1. `installSplashScreen()` AVANT `super.onCreate` → le splash système s'affiche
 *     immédiatement (thème `Theme.CacheCrout.Splash`), puis bascule sur `Theme.CacheCrout`.
 *  2. `enableEdgeToEdge()` → l'app dessine derrière les barres système (edge-to-edge).
 *  3. `setContent { CacheCroutTheme { ... } }` → tout le rendu est en Compose.
 *
 * NB : on utilise `ComponentActivity` (et non `AppCompatActivity`) car le thème de marque
 * hérite d'un thème Material et non AppCompat. Le changement de thème/langue dans l'app
 * (écran Réglages) est hors périmètre des séances ; il demandera `AppCompatActivity`.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CacheCroutTheme {
                AppRoot()
            }
        }
    }
}
