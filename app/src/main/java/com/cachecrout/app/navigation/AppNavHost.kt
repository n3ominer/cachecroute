package com.cachecrout.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cachecrout.app.features.auth.presentation.LoginScreen
import com.cachecrout.app.features.auth.presentation.SignupScreen
import com.cachecrout.app.features.home.presentation.HomeScreen
import com.cachecrout.app.features.onboarding.presentation.OnboardingScreen
import com.cachecrout.app.features.splash.presentation.SplashScreen

/**
 * Racine de l'interface : aiguille vers l'écran de départ décidé par `RootViewModel`.
 *
 * PÉDAGO : tant que l'état vaut `Loading`, on affiche le splash de marque (le splash SYSTÈME est
 * encore devant, voir `MainActivity.setKeepOnScreenCondition` — le relais est invisible). Dès que
 * l'état est connu, on construit le `NavHost` sur la bonne destination de départ.
 */
@Composable
fun AppRoot(rootViewModel: RootViewModel = hiltViewModel()) {
    val start by rootViewModel.startDestination.collectAsStateWithLifecycle()

    when (val destination = start) {
        StartDestination.Loading -> SplashScreen()
        else -> AppNavHost(start = destination, rootViewModel = rootViewModel)
    }
}

/**
 * Graphe de navigation de l'app.
 *
 * PÉDAGO :
 *  - `RootViewModel` donne la destination INITIALE, et uniquement elle : on la fige avec
 *    `remember` pour que le graphe ne soit pas reconstruit à chaque changement de session.
 *  - Les transitions suivantes se font par navigation EXPLICITE avec `popUpTo` : une fois
 *    l'onboarding passé, l'auth franchie ou la déconnexion faite, le bouton « Retour » ne doit
 *    pas ramener à l'écran précédent.
 */
@Composable
private fun AppNavHost(
    start: StartDestination,
    rootViewModel: RootViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val startRoute = remember { start.toRoute() }

    NavHost(navController = navController, startDestination = startRoute) {
        composable<Onboarding> {
            OnboardingScreen(
                onFinished = {
                    rootViewModel.markOnboardingSeen()
                    navController.navigate(Login) {
                        popUpTo<Onboarding> { inclusive = true }
                    }
                },
            )
        }
        composable<Login> {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(Signup) },
                onAuthenticated = { navController.navigateToHome() },
            )
        }
        composable<Signup> {
            SignupScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onAuthenticated = { navController.navigateToHome() },
            )
        }
        composable<Home> {
            HomeScreen(
                onSignedOut = {
                    navController.navigate(Login) {
                        popUpTo<Home> { inclusive = true }
                    }
                },
            )
        }
    }
}

/** Entrée dans l'app : on vide tout le flux d'authentification de la pile. */
private fun NavHostController.navigateToHome() {
    navigate(Home) {
        popUpTo<Login> { inclusive = true }
    }
}

/** Traduit l'état de départ en route typée. */
private fun StartDestination.toRoute(): Any = when (this) {
    StartDestination.Onboarding -> Onboarding
    StartDestination.Auth -> Login
    StartDestination.Home -> Home
    StartDestination.Loading -> Login // inatteignable : on n'affiche pas le NavHost en Loading
}
