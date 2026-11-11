package com.cachecrout.app.navigation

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
 * S1-02 — À COMPLÉTER : passe au vert quand `RootViewModel` calcule le bon `StartDestination`.
 *
 * PÉDAGO : `Dispatchers.setMain(...)` branche `viewModelScope` (qui tourne sur Main) sur un
 * dispatcher de test contrôlable.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onboarding_non_vu_demarre_sur_Onboarding() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = false))
        val dest = vm.startDestination.first { it !is StartDestination.Loading }
        assertEquals(StartDestination.Onboarding, dest)
    }

    @Test
    fun onboarding_vu_demarre_sur_Home() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = true))
        val dest = vm.startDestination.first { it !is StartDestination.Loading }
        assertEquals(StartDestination.Home, dest)
    }

    @Test
    fun markOnboardingSeen_fait_passer_a_Home() = runTest {
        val vm = RootViewModel(FakeOnboardingRepository(seen = false))
        vm.markOnboardingSeen()
        val dest = vm.startDestination.first { it is StartDestination.Home }
        assertEquals(StartDestination.Home, dest)
    }
}
