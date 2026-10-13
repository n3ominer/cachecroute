package com.cachecrout.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cachecrout.app.features.home.presentation.HomeScreen

/**
 * Racine de navigation de l'application.
 *
 * PÉDAGO : un seul `NavHost` pour toute l'app (single-activity). Dans le socle il n'affiche
 * que l'accueil ; chaque séance branche ses écrans ici. La décision « quel écran au
 * démarrage ? » (onboarding vu ? connecté ? maison choisie ?) arrivera avec un `RootViewModel`
 * en séance 1.
 */
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Home,
    ) {
        composable<Home> { HomeScreen() }
    }
}
