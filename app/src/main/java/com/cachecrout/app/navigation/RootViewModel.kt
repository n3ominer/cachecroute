package com.cachecrout.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.house.domain.HouseRepository
import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Décide de l'écran de départ. **Seul endroit** qui porte cette décision.
 *
 * PÉDAGO :
 *  - `combine(...)` fusionne quatre flux en un seul état : le drapeau d'onboarding, la session
 *    d'authentification, la maison courante, et la durée minimale du splash. Tant qu'une source n'a
 *    rien émis, on reste sur `Loading` (le splash reste à l'écran, voir
 *    `MainActivity.setKeepOnScreenCondition`).
 *  - Les sources sont RÉACTIVES : se connecter, se déconnecter, entrer dans une maison ou la
 *    rejoindre recalcule l'état de départ tout seul.
 *
 * Tableau de vérité :
 *   durée de splash non écoulée                        → Loading
 *   onboardingSeen == false                            → Onboarding
 *   onboardingSeen && user == null                     → Auth
 *   onboardingSeen && user != null && house == null     → House
 *   onboardingSeen && user != null && house != null     → Home
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    authRepository: AuthRepository,
    houseRepository: HouseRepository,
) : ViewModel() {

    /**
     * Durée minimale d'affichage du splash : les sources (DataStore, session) répondent en quelques
     * millisecondes, donc sans ce plancher l'écran de lancement ne serait qu'un clignotement.
     *
     * PÉDAGO : le drapeau est posé UNE fois, dans `init`, et porté par un `MutableStateFlow`
     * (source CHAUDE). Avec un `flow { }` froid, `WhileSubscribed` le relancerait à chaque
     * ré-abonnement — et le splash réapparaîtrait au retour d'arrière-plan.
     */
    private val splashDelayElapsed = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            delay(SPLASH_MINIMUM_DURATION_MS)
            splashDelayElapsed.value = true
        }
    }

    val startDestination: StateFlow<StartDestination> =
        combine(
            onboardingRepository.onboardingSeen,
            authRepository.authState,
            houseRepository.currentHouse(),
            splashDelayElapsed.asStateFlow(),
        ) { seen, user, house, splashDone ->
            when {
                !splashDone -> StartDestination.Loading
                !seen -> StartDestination.Onboarding
                user == null -> StartDestination.Auth
                house == null -> StartDestination.House
                else -> StartDestination.Home
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StartDestination.Loading,
        )

    /**
     * Instantané « l'utilisateur a-t-il déjà une maison courante ? », lu au moment où l'on quitte
     * le flux d'authentification.
     *
     * PÉDAGO : se reconnecter dans la même session ne fait pas perdre la maison (le repository est
     * un singleton). Sans ce drapeau, on renverrait l'utilisateur sur l'écran de choix alors qu'il
     * a déjà un foyer. `Eagerly` garantit que la valeur est à jour avant le premier clic.
     */
    val hasHouse: StateFlow<Boolean> = houseRepository.currentHouse()
        .map { it != null }
        .stateIn(scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = false)

    /** Appelé quand l'utilisateur termine (ou passe) l'onboarding. */
    fun markOnboardingSeen() {
        viewModelScope.launch { onboardingRepository.setOnboardingSeen() }
    }

    private companion object {
        /** Aligné sur la version iOS (`RootModel.minimumSplashDurationNanoseconds`). */
        const val SPLASH_MINIMUM_DURATION_MS = 4_000L
    }
}
