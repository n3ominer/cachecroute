package com.cachecrout.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Décide de l'écran de départ. **Seul endroit** qui porte cette décision.
 *
 * PÉDAGO :
 *  - `stateIn(...)` transforme un `Flow` froid en `StateFlow` chaud avec une valeur initiale
 *    (`Loading`) : tant qu'on n'a pas lu le drapeau, on reste sur le splash.
 *  - En séance 2, on remplacera le simple `map` par un `combine(onboarding, session, maison)`.
 *
 * Tableau de vérité (version séance 1) :
 *   onboardingSeen == false  → Onboarding
 *   onboardingSeen == true   → Home
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    val startDestination: StateFlow<StartDestination> =
        onboardingRepository.onboardingSeen
            .map { seen -> if (seen) StartDestination.Home else StartDestination.Onboarding }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = StartDestination.Loading,
            )

    /** Appelé quand l'utilisateur termine (ou passe) l'onboarding. */
    fun markOnboardingSeen() {
        viewModelScope.launch { onboardingRepository.setOnboardingSeen() }
    }
}
