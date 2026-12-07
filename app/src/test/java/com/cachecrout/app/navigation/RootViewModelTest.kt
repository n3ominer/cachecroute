package com.cachecrout.app.navigation

import com.cachecrout.app.features.auth.data.FakeAuthRepository
import com.cachecrout.app.features.house.FakeHouseRepository
import com.cachecrout.app.features.house.domain.House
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
 * S2-06 — tableau de vérité de l'écran de départ (`RootViewModel`) : onboarding + session + maison
 * (+ durée minimale de splash).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val demoHouse = House(id = "lilas", name = "Coloc des Lilas", code = "4827")

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private suspend fun loggedInAuth() =
        FakeAuthRepository().also { it.signIn("demo@cachecrout.app", "motdepasse1") }

    @Test
    fun onboarding_non_vu_demarre_sur_Onboarding() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = false),
            FakeAuthRepository(),
            FakeHouseRepository(),
        )
        assertEquals(
            StartDestination.Onboarding,
            vm.startDestination.first { it !is StartDestination.Loading },
        )
    }

    @Test
    fun vu_mais_deconnecte_demarre_sur_Auth() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = true),
            FakeAuthRepository(),
            FakeHouseRepository(),
        )
        assertEquals(
            StartDestination.Auth,
            vm.startDestination.first { it !is StartDestination.Loading },
        )
    }

    @Test
    fun connecte_sans_maison_demarre_sur_House() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = true),
            loggedInAuth(),
            FakeHouseRepository(initial = null),
        )
        assertEquals(
            StartDestination.House,
            vm.startDestination.first { it !is StartDestination.Loading },
        )
    }

    @Test
    fun connecte_avec_maison_demarre_sur_Home() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = true),
            loggedInAuth(),
            FakeHouseRepository(initial = demoHouse),
        )
        assertEquals(
            StartDestination.Home,
            vm.startDestination.first { it !is StartDestination.Loading },
        )
    }

    @Test
    fun markOnboardingSeen_fait_passer_de_Onboarding_a_Auth() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = false),
            FakeAuthRepository(),
            FakeHouseRepository(),
        )
        vm.markOnboardingSeen()
        assertEquals(
            StartDestination.Auth,
            vm.startDestination.first { it is StartDestination.Auth },
        )
    }

    @Test
    fun rejoindre_une_maison_fait_passer_de_House_a_Home() = runTest {
        val house = FakeHouseRepository(initial = null, validCode = "4827")
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), loggedInAuth(), house)
        assertEquals(
            StartDestination.House,
            vm.startDestination.first { it !is StartDestination.Loading },
        )
        house.joinHouse("4827")
        assertEquals(
            StartDestination.Home,
            vm.startDestination.first { it is StartDestination.Home },
        )
    }

    @Test
    fun hasHouse_reflete_la_maison_courante() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = true),
            loggedInAuth(),
            FakeHouseRepository(initial = demoHouse),
        )
        assertEquals(true, vm.hasHouse.first { it })
    }

    @Test
    fun tant_que_la_duree_de_splash_court_on_reste_sur_Loading() = runTest {
        val vm = RootViewModel(
            FakeOnboardingRepository(seen = true),
            FakeAuthRepository(),
            FakeHouseRepository(),
        )
        // On s'abonne (le StateFlow est démarré par le premier collecteur) sans laisser filer le
        // temps virtuel au-delà du plancher d'affichage du splash.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.startDestination.collect { } }
        advanceTimeBy(1_000)
        assertEquals(StartDestination.Loading, vm.startDestination.value)
    }
}
