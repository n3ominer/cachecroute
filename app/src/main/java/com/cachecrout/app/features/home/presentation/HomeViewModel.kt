package com.cachecrout.app.features.home.presentation

import androidx.lifecycle.ViewModel
import com.cachecrout.app.features.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel de l'accueil (placeholder). Fournit le pseudo à afficher et la déconnexion.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    /** Pseudo affiché (à défaut, l'email). */
    val displayName: String? = authRepository.currentUser?.pseudo ?: authRepository.currentUser?.email

    fun signOut() = authRepository.signOut()
}
