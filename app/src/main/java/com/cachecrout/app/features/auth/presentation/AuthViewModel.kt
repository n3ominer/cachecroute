package com.cachecrout.app.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.R
import com.cachecrout.app.core.Validators
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.auth.domain.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel partagé par Connexion et Inscription.
 *
 * PÉDAGO :
 *  - `StateFlow<AuthUiState>` = état observable de l'écran ; on le modifie avec `update { copy(...) }`.
 *  - validation d'abord (Validators), puis appel du repository, puis mise à jour de l'état
 *    (chargement / erreur / succès).
 *  - événement ponctuel « authentifié → naviguer » : un `Channel` consommé UNE fois (patron unique
 *    pour les événements de navigation, à ne pas confondre avec l'état durable).
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _authenticated = Channel<Unit>(Channel.BUFFERED)
    val authenticated: Flow<Unit> = _authenticated.receiveAsFlow()

    fun onPseudoChange(value: String) = _state.update { it.copy(pseudo = value, pseudoError = null, globalError = null) }
    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, globalError = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null, globalError = null) }
    fun onConfirmChange(value: String) = _state.update { it.copy(confirmPassword = value, confirmError = null, globalError = null) }

    fun submitLogin() {
        val s = _state.value
        val emailError = if (!Validators.isValidEmail(s.email)) R.string.err_email_invalid else null
        val passwordError = if (!Validators.isValidPassword(s.password)) R.string.helper_password_min else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError, globalError = null) }
            return
        }
        launchAuth { authRepository.signIn(s.email, s.password) }
    }

    fun submitSignup() {
        val s = _state.value
        val pseudoError = if (!Validators.isValidPseudo(s.pseudo)) R.string.err_pseudo_required else null
        val emailError = if (!Validators.isValidEmail(s.email)) R.string.err_email_invalid else null
        val passwordError = if (!Validators.isValidPassword(s.password)) R.string.helper_password_min else null
        val confirmError = if (!Validators.passwordsMatch(s.password, s.confirmPassword)) R.string.err_password_mismatch else null
        if (pseudoError != null || emailError != null || passwordError != null || confirmError != null) {
            _state.update {
                it.copy(pseudoError = pseudoError, emailError = emailError, passwordError = passwordError, confirmError = confirmError, globalError = null)
            }
            return
        }
        launchAuth { authRepository.signUp(s.pseudo, s.email, s.password) }
    }

    /** Lance une opération d'auth : passe en chargement, puis traite le résultat. */
    private fun launchAuth(operation: suspend () -> AuthResult) {
        _state.update { it.copy(isLoading = true, globalError = null, emailError = null, passwordError = null, confirmError = null) }
        viewModelScope.launch {
            when (val result = operation()) {
                is AuthResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _authenticated.send(Unit)
                }
                is AuthResult.Failure -> {
                    _state.update { it.copy(isLoading = false, globalError = result.error.toMessageRes()) }
                }
            }
        }
    }
}
