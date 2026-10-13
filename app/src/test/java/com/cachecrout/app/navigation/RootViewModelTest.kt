package com.cachecrout.app.navigation

import com.cachecrout.app.features.auth.data.FakeAuthRepository
import com.cachecrout.app.features.house.FakeHouseRepository
import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.onboarding.FakeOnboardingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * S2-06 — tableau de vérité de l'écran de départ (`RootViewModel`), combinant onboarding + session
 * + maison.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val demoHouse = House(id = "lilas", name = "Coloc des Lilas", code = "4827")

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private suspend fun loggedInAuth() = FakeAuthRepository().also { it.signIn("demo@cachecrout.app", "motdepasse1") }

    @Test
    fun onboarding_non_vu_demarre_sur_Onboarding() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = false), FakeAuthRepository(), FakeHouseRepository())
        assertEquals(StartDestination.Onboarding, vm.startDestination.first { it !is StartDestination.Loading })
    }

    @Test
    fun vu_mais_deconnecte_demarre_sur_Auth() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), FakeAuthRepository(), FakeHouseRepository())
        assertEquals(StartDestination.Auth, vm.startDestination.first { it !is StartDestination.Loading })
    }

    @Test
    fun connecte_sans_maison_demarre_sur_House() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), loggedInAuth(), FakeHouseRepository(initial = null))
        assertEquals(StartDestination.House, vm.startDestination.first { it !is StartDestination.Loading })
    }

    @Test
    fun connecte_avec_maison_demarre_sur_Home() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true), loggedInAuth(), FakeHouseRepository(initial = demoHouse))
        assertEquals(StartDestination.Home, vm.startDestination.first { it !is StartDestination.Loading })
    }
}
