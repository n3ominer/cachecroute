package com.cachecrout.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.cachecrout.app.navigation.AppRoot
import com.cachecrout.app.navigation.RootViewModel
import com.cachecrout.app.navigation.StartDestination
import com.cachecrout.app.ui.theme.CacheCroutTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Unique activité de l'app (architecture « single-activity » + Navigation Compose).
 *
 * PÉDAGO : l'ordre est important.
 *  1. `installSplashScreen()` AVANT `super.onCreate`.
 *  2. On GARDE le splash tant que `RootViewModel` n'a pas tranché l'écran de départ
 *     (`setKeepOnScreenCondition`) — **sans délai artificiel**.
 *  3. `enableEdgeToEdge()` puis `setContent { CacheCroutTheme { AppRoot() } }`.
 *
 * `by viewModels()` donne l'instance de `RootViewModel` de l'activité ; on la passe à `AppRoot`
 * pour que le splash et la navigation partagent le même état.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val rootViewModel: RootViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition {
            rootViewModel.startDestination.value is StartDestination.Loading
        }
        enableEdgeToEdge()
        setContent {
            CacheCroutTheme {
                AppRoot(rootViewModel)
            }
        }
    }
}
