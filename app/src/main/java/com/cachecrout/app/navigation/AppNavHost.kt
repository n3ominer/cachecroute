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
import androidx.navigation.toRoute
import com.cachecrout.app.features.auth.presentation.LoginScreen
import com.cachecrout.app.features.auth.presentation.SignupScreen
import com.cachecrout.app.features.home.presentation.HomeScreen
import com.cachecrout.app.features.house.presentation.CreateHouseScreen
import com.cachecrout.app.features.house.presentation.HouseChoiceScreen
import com.cachecrout.app.features.house.presentation.HouseCreatedScreen
import com.cachecrout.app.features.house.presentation.JoinHouseScreen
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
 *    `remember` pour que le graphe ne soit pas reconstruit à chaque changement de session ou de
 *    maison.
 *  - Les transitions suivantes se font par navigation EXPLICITE avec `popUpTo` : une fois
 *    l'onboarding passé, l'auth franchie ou la maison choisie, le bouton « Retour » ne doit pas
 *    ramener en arrière dans le parcours.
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
                onAuthenticated = { navController.leaveAuth(rootViewModel.hasHouse.value) },
            )
        }
        composable<Signup> {
            SignupScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onAuthenticated = { navController.leaveAuth(rootViewModel.hasHouse.value) },
            )
        }
        composable<HouseChoice> {
            HouseChoiceScreen(
                onCreate = { navController.navigate(CreateHouse) },
                onJoin = { navController.navigate(JoinHouse) },
            )
        }
        composable<CreateHouse> {
            CreateHouseScreen(
                onBack = { navController.popBackStack() },
                onCreated = { code, name -> navController.navigate(HouseCreated(code, name)) },
            )
        }
        composable<HouseCreated> { entry ->
            val route = entry.toRoute<HouseCreated>()
            HouseCreatedScreen(
                code = route.code,
                name = route.name,
                onAccessStock = { navController.navigateToHome() },
            )
        }
        composable<JoinHouse> {
            JoinHouseScreen(
                onBack = { navController.popBackStack() },
                onJoined = { navController.navigateToHome() },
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

/**
 * Sortie du flux d'authentification : on vide la pile d'auth, et on va au choix de maison — ou
 * directement à l'accueil si l'utilisateur a déjà une maison courante (reconnexion).
 */
private fun NavHostController.leaveAuth(hasHouse: Boolean) {
    navigate(if (hasHouse) Home else HouseChoice) {
        popUpTo<Login> { inclusive = true }
    }
}

/** Sortie du flux maison : on vide tout le parcours de choix de maison. */
private fun NavHostController.navigateToHome() {
    navigate(Home) {
        popUpTo<HouseChoice> { inclusive = true }
    }
}

/** Traduit l'état de départ en route typée. */
private fun StartDestination.toRoute(): Any = when (this) {
    StartDestination.Onboarding -> Onboarding
    StartDestination.Auth -> Login
    StartDestination.House -> HouseChoice
    StartDestination.Home -> Home
    StartDestination.Loading -> Login // inatteignable : on n'affiche pas le NavHost en Loading
}
