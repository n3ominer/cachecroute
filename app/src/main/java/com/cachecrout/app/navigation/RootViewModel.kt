package com.cachecrout.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.house.domain.HouseRepository
import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Décide de l'écran de départ. **Seul endroit** qui porte cette décision.
 *
 * PÉDAGO : `combine(...)` fusionne trois flux (onboarding + session + maison) en un seul état de
 * départ. Tant qu'on n'a rien lu, on reste sur `Loading` (le splash reste).
 *
 * Tableau de vérité :
 *   onboardingSeen == false                       → Onboarding
 *   onboardingSeen && user == null                → Auth
 *   onboardingSeen && user != null && house == null → House
 *   onboardingSeen && user != null && house != null → Home
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    authRepository: AuthRepository,
    houseRepository: HouseRepository,
) : ViewModel() {

    val startDestination: StateFlow<StartDestination> =
        combine(
            onboardingRepository.onboardingSeen,
            authRepository.authState,
            houseRepository.currentHouse(),
        ) { seen, user, house ->
            when {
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

    /** Appelé quand l'utilisateur termine (ou passe) l'onboarding. */
    fun markOnboardingSeen() {
        viewModelScope.launch { onboardingRepository.setOnboardingSeen() }
    }
}
