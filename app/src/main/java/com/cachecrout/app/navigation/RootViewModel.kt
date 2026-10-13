package com.cachecrout.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.auth.domain.AuthRepository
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
 * PÉDAGO : `combine(...)` fusionne plusieurs flux (onboarding + session) en un seul état. Tant
 * qu'on n'a rien lu, on reste sur `Loading` (le splash reste). En séance 2, on ajoutera la maison.
 *
 * Tableau de vérité :
 *   onboardingSeen == false            → Onboarding
 *   onboardingSeen && user == null     → Auth
 *   onboardingSeen && user != null     → Home
 */
@HiltViewModel
class RootViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    val startDestination: StateFlow<StartDestination> =
        combine(onboardingRepository.onboardingSeen, authRepository.authState) { seen, user ->
            when {
                !seen -> StartDestination.Onboarding
                user == null -> StartDestination.Auth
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
