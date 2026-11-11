package com.cachecrout.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cachecrout.app.features.home.presentation.HomeScreen
import com.cachecrout.app.features.onboarding.presentation.OnboardingScreen

/**
 * Racine de navigation. Tant que `RootViewModel` renvoie `Loading`, on n'affiche rien : le splash
 * système reste à l'écran (voir `MainActivity.setKeepOnScreenCondition`). Dès que l'état est connu,
 * on construit le `NavHost` avec la bonne destination de départ.
 *
 * PÉDAGO : le `RootViewModel` donne la destination INITIALE ; les transitions suivantes (onboarding
 * terminé → accueil) se font par navigation explicite avec `popUpTo` pour vider l'onboarding de la
 * pile (le bouton « Retour » ne doit pas y revenir).
 */
@Composable
fun AppRoot(rootViewModel: RootViewModel = hiltViewModel()) {
    val start by rootViewModel.startDestination.collectAsStateWithLifecycle()

    when (start) {
        StartDestination.Loading -> Unit // le splash reste affiché
        else -> {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = start.toRoute(),
            ) {
                composable<Onboarding> {
                    OnboardingScreen(
                        onFinished = {
                            rootViewModel.markOnboardingSeen()
                            navController.navigate(Home) {
                                popUpTo<Onboarding> { inclusive = true }
                            }
                        },
                    )
                }
                composable<Home> { HomeScreen() }
            }
        }
    }
}

/** Traduit l'état de départ en route typée. */
private fun StartDestination.toRoute(): Any = when (this) {
    StartDestination.Onboarding -> Onboarding
    StartDestination.Home -> Home
    StartDestination.Loading -> Home // inatteignable : on n'affiche pas le NavHost en Loading
}
