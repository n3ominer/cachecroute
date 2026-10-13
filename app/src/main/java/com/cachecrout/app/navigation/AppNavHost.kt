package com.cachecrout.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

/**
 * Racine de navigation. Tant que `RootViewModel` renvoie `Loading`, on n'affiche rien (le splash
 * reste). Ensuite, le `NavHost` démarre sur la bonne destination et les transitions se font par
 * navigation explicite avec `popUpTo`.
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
                            navController.navigate(Login) { popUpTo<Onboarding> { inclusive = true } }
                        },
                    )
                }
                composable<Login> {
                    LoginScreen(
                        onNavigateToSignup = { navController.navigate(Signup) },
                        onAuthenticated = {
                            navController.navigate(HouseChoice) { popUpTo<Login> { inclusive = true } }
                        },
                    )
                }
                composable<Signup> {
                    SignupScreen(
                        onNavigateToLogin = { navController.popBackStack() },
                        onAuthenticated = {
                            navController.navigate(HouseChoice) { popUpTo<Login> { inclusive = true } }
                        },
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
                        onAccessStock = {
                            navController.navigate(Home) { popUpTo<HouseChoice> { inclusive = true } }
                        },
                    )
                }
                composable<JoinHouse> {
                    JoinHouseScreen(
                        onBack = { navController.popBackStack() },
                        onJoined = {
                            navController.navigate(Home) { popUpTo<HouseChoice> { inclusive = true } }
                        },
                    )
                }
                composable<Home> {
                    HomeScreen(
                        onSignedOut = {
                            navController.navigate(Login) { popUpTo<Home> { inclusive = true } }
                        },
                    )
                }
            }
        }
    }
}

/** Traduit l'état de départ en route typée. */
private fun StartDestination.toRoute(): Any = when (this) {
    StartDestination.Onboarding -> Onboarding
    StartDestination.Auth -> Login
    StartDestination.House -> HouseChoice
    StartDestination.Home -> Home
    StartDestination.Loading -> Home // inatteignable
}
