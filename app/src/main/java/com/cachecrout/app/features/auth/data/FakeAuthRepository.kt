package com.cachecrout.app.features.auth.data

import com.cachecrout.app.features.auth.domain.AuthError
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.auth.domain.AuthResult
import com.cachecrout.app.features.auth.domain.AuthUser
import com.cachecrout.app.core.Validators
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implémentation EN MÉMOIRE de l'authentification. Plan B sans réseau (`-PuseFakeAuth=true`) et
 * base des tests. Compte de démonstration pré-créé : `demo@cachecrout.app` / `motdepasse1`.
 */
@Singleton
class FakeAuthRepository @Inject constructor() : AuthRepository {

    private data class Account(val user: AuthUser, val password: String)

    private val accounts = mutableMapOf<String, Account>()
    private val state = MutableStateFlow<AuthUser?>(null)

    init {
        val demo = AuthUser(uid = "demo-uid", pseudo = "Démo", email = DEMO_EMAIL)
        accounts[DEMO_EMAIL] = Account(demo, DEMO_PASSWORD)
    }

    override val authState: Flow<AuthUser?> = state.asStateFlow()
    override val currentUser: AuthUser? get() = state.value

    override suspend fun signUp(pseudo: String, email: String, password: String): AuthResult {
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) return AuthResult.Failure(AuthError.EmailAlreadyInUse)
        if (!Validators.isValidPassword(password)) return AuthResult.Failure(AuthError.WeakPassword)
        val user = AuthUser(uid = key, pseudo = pseudo.trim(), email = email.trim())
        accounts[key] = Account(user, password)
        state.value = user
        return AuthResult.Success(user)
    }

    override suspend fun signIn(email: String, password: String): AuthResult {
        val account = accounts[email.trim().lowercase()]
            ?: return AuthResult.Failure(AuthError.InvalidCredentials)
        if (account.password != password) return AuthResult.Failure(AuthError.InvalidCredentials)
        state.value = account.user
        return AuthResult.Success(account.user)
    }

    override fun signOut() {
        state.value = null
    }

    private companion object {
        const val DEMO_EMAIL = "demo@cachecrout.app"
        const val DEMO_PASSWORD = "motdepasse1"
    }
}
