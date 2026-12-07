package com.cachecrout.app.features.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.house.domain.HouseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel de l'accueil (placeholder). Fournit le pseudo, la maison courante, et la déconnexion.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    houseRepository: HouseRepository,
) : ViewModel() {

    /** Pseudo affiché (à défaut, l'email). */
    val displayName: String? = authRepository.currentUser?.pseudo ?: authRepository.currentUser?.email

    /** Maison courante (nom + code affichés sur l'accueil). */
    val house: StateFlow<House?> = houseRepository.currentHouse()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun signOut() = authRepository.signOut()
}
