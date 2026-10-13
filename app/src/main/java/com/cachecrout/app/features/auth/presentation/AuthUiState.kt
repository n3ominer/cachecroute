package com.cachecrout.app.features.auth.presentation

import androidx.annotation.StringRes
import com.cachecrout.app.R
import com.cachecrout.app.features.auth.domain.AuthError

/**
 * État UNIQUE des écrans d'authentification : les 5 états des maquettes (vide, rempli, erreur de
 * champ, erreur globale, chargement) sont tous des variantes de ce même `data class`.
 *
 * PÉDAGO : les erreurs sont des `@StringRes Int?` (identifiant de chaîne) — l'écran les transforme
 * en texte via `stringResource`, ce qui garde le ViewModel indépendant de la langue.
 */
data class AuthUiState(
    val pseudo: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    @StringRes val pseudoError: Int? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val confirmError: Int? = null,
    @StringRes val globalError: Int? = null,
    val isLoading: Boolean = false,
)

/** Message global (carte d'erreur) correspondant à une erreur métier. */
@StringRes
fun AuthError.toMessageRes(): Int = when (this) {
    AuthError.InvalidEmail -> R.string.err_email_invalid
    AuthError.InvalidCredentials -> R.string.err_login_global
    AuthError.EmailAlreadyInUse -> R.string.err_signup_global
    AuthError.WeakPassword -> R.string.err_weak_password
    AuthError.Network -> R.string.err_network
    AuthError.TooManyAttempts -> R.string.err_too_many
    AuthError.Unknown -> R.string.err_generic
}
