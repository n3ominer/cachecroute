package com.cachecrout.app.navigation

import com.cachecrout.app.features.auth.data.FakeAuthRepository
import com.cachecrout.app.features.onboarding.FakeOnboardingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * S1-02 / S1-10 — `RootViewModel` combine onboarding + session (+ durée minimale de splash) pour
 * choisir l'écran de départ.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onboarding_non_vu_demarre_sur_Onboarding() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = false), FakeAuthRepository())
        val dest = vm.startDestination.first { it !is StartDestination.Loading }
        assertEquals(StartDestination.Onboarding, dest)
    }

    @Test
    fun onboarding_vu_et_deconnecte_demarre_sur_Auth() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), FakeAuthRepository())
        val dest = vm.startDestination.first { it !is StartDestination.Loading }
        assertEquals(StartDestination.Auth, dest)
    }

    @Test
    fun onboarding_vu_et_connecte_demarre_sur_Home() = runTest {
        val auth = FakeAuthRepository()
        auth.signIn("demo@cachecrout.app", "motdepasse1")
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), auth)
        val dest = vm.startDestination.first { it !is StartDestination.Loading }
        assertEquals(StartDestination.Home, dest)
    }

    @Test
    fun markOnboardingSeen_fait_passer_de_Onboarding_a_Auth() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = false), FakeAuthRepository())
        vm.markOnboardingSeen()
        val dest = vm.startDestination.first { it is StartDestination.Auth }
        assertEquals(StartDestination.Auth, dest)
    }

    @Test
    fun tant_que_la_duree_de_splash_court_on_reste_sur_Loading() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), FakeAuthRepository())
        // On s'abonne (le StateFlow est démarré par le premier collecteur) sans laisser filer le
        // temps virtuel au-delà du plancher d'affichage du splash.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.startDestination.collect { } }
        advanceTimeBy(1_000)
        assertEquals(StartDestination.Loading, vm.startDestination.value)
    }
}
