package com.cachecrout.app.features.auth

import com.cachecrout.app.R
import com.cachecrout.app.features.auth.data.FakeAuthRepository
import com.cachecrout.app.features.auth.presentation.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * S1-10 — À COMPLÉTER : `AuthViewModel` (validation → repository → état / événement).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun connexion_reussie_emet_un_evenement_et_termine_le_chargement() = runTest {
        val vm = AuthViewModel(FakeAuthRepository())
        var authenticated = false
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.authenticated.collect { authenticated = true } }

        vm.onEmailChange("demo@cachecrout.app")
        vm.onPasswordChange("motdepasse1")
        vm.submitLogin()
        advanceUntilIdle()

        assertTrue("l'événement d'authentification doit être émis", authenticated)
        assertFalse(vm.state.value.isLoading)
        assertNull(vm.state.value.globalError)
    }

    @Test
    fun connexion_mauvais_mot_de_passe_affiche_une_erreur_globale() = runTest {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.onEmailChange("demo@cachecrout.app")
        vm.onPasswordChange("mauvaismdp") // longueur OK mais incorrect
        vm.submitLogin()
        advanceUntilIdle()

        assertEquals(R.string.err_login_global, vm.state.value.globalError)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun connexion_email_invalide_bloque_avant_le_repository() = runTest {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.onEmailChange("pas-un-email")
        vm.onPasswordChange("motdepasse1")
        vm.submitLogin()
        advanceUntilIdle()

        assertEquals(R.string.err_email_invalid, vm.state.value.emailError)
        assertNull(vm.state.value.globalError)
    }

    @Test
    fun inscription_reussie_emet_un_evenement() = runTest {
        val vm = AuthViewModel(FakeAuthRepository())
        var authenticated = false
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.authenticated.collect { authenticated = true } }

        vm.onPseudoChange("Margaux")
        vm.onEmailChange("margaux@coloc.io")
        vm.onPasswordChange("motdepasse1")
        vm.onConfirmChange("motdepasse1")
        vm.submitSignup()
        advanceUntilIdle()

        assertTrue(authenticated)
        assertNull(vm.state.value.globalError)
    }
}
