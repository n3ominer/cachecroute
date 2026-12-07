package com.cachecrout.app.features.auth.data

import com.cachecrout.app.features.auth.domain.AuthRepository
import com.cachecrout.app.features.auth.domain.AuthResult
import com.cachecrout.app.features.auth.domain.AuthUser
import com.cachecrout.app.features.auth.domain.mapFirebaseAuthError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implémentation Firebase de l'authentification (email / mot de passe).
 *
 * PÉDAGO :
 *  - `authState` : on transforme l'« AuthStateListener » impératif de Firebase en `Flow` avec
 *    `callbackFlow { ... awaitClose { ... } }` (patron classique callback → Flow).
 *  - `.await()` (kotlinx-coroutines-play-services) transforme une `Task` Firebase en `suspend`.
 *  - On attrape l'exception, on récupère son `errorCode` et on le traduit via `mapFirebaseAuthError`
 *    (fonction pure, testée séparément).
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override val authState: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toAuthUser())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override val currentUser: AuthUser? get() = auth.currentUser?.toAuthUser()

    override suspend fun signUp(pseudo: String, email: String, password: String): AuthResult = try {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        result.user?.updateProfile(userProfileChangeRequest { displayName = pseudo.trim() })?.await()
        val user = result.user
        if (user != null) {
            AuthResult.Success(AuthUser(uid = user.uid, pseudo = pseudo.trim(), email = user.email))
        } else {
            AuthResult.Failure(com.cachecrout.app.features.auth.domain.AuthError.Unknown)
        }
    } catch (e: Exception) {
        AuthResult.Failure(mapFirebaseAuthError((e as? FirebaseAuthException)?.errorCode))
    }

    override suspend fun signIn(email: String, password: String): AuthResult = try {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user
        if (user != null) AuthResult.Success(user.toAuthUser())
        else AuthResult.Failure(com.cachecrout.app.features.auth.domain.AuthError.Unknown)
    } catch (e: Exception) {
        AuthResult.Failure(mapFirebaseAuthError((e as? FirebaseAuthException)?.errorCode))
    }

    override fun signOut() = auth.signOut()

    private fun FirebaseUser.toAuthUser() = AuthUser(uid = uid, pseudo = displayName, email = email)
}
