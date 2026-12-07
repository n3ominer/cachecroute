package com.cachecrout.app.features.house

import com.cachecrout.app.features.house.presentation.JoinHouseViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * S2-05 — À COMPLÉTER : logique du code à 4 chiffres (`JoinHouseViewModel`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class JoinHouseViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onDigit_ajoute_au_plus_quatre_chiffres() {
        val vm = JoinHouseViewModel(FakeHouseRepository())
        "48271".forEach { vm.onDigit(it) }
        assertEquals("4827", vm.state.value.code)
    }

    @Test
    fun onBackspace_supprime_le_dernier() {
        val vm = JoinHouseViewModel(FakeHouseRepository())
        "48".forEach { vm.onDigit(it) }
        vm.onBackspace()
        assertEquals("4", vm.state.value.code)
    }

    @Test
    fun code_correct_emet_joined() = runTest {
        val vm = JoinHouseViewModel(FakeHouseRepository(validCode = "4827"))
        var joined = false
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.joined.collect { joined = true } }
        "4827".forEach { vm.onDigit(it) }
        vm.validate()
        advanceUntilIdle()
        assertTrue(joined)
        assertFalse(vm.state.value.error)
    }

    @Test
    fun code_invalide_declenche_une_erreur_et_la_secousse() = runTest {
        val vm = JoinHouseViewModel(FakeHouseRepository(validCode = "4827"))
        "0000".forEach { vm.onDigit(it) }
        vm.validate()
        advanceUntilIdle()
        assertTrue(vm.state.value.error)
        assertEquals(1, vm.state.value.shakeTrigger)
    }

    @Test
    fun premier_chiffre_apres_erreur_efface_l_erreur() = runTest {
        val vm = JoinHouseViewModel(FakeHouseRepository(validCode = "4827"))
        "0000".forEach { vm.onDigit(it) }
        vm.validate()
        advanceUntilIdle()
        vm.onDigit('1')
        assertFalse(vm.state.value.error)
        assertEquals("1", vm.state.value.code)
    }
}
