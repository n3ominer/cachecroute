package com.cachecrout.app.features.onboarding

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.cachecrout.app.features.onboarding.data.OnboardingRepositoryImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * S1-01 — À COMPLÉTER : ces tests passent au vert une fois `OnboardingRepositoryImpl` écrit.
 *
 * PÉDAGO : on teste le repository avec un DataStore TEMPORAIRE (un dossier jetable), sans Android.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun TestScope.newRepository() = OnboardingRepositoryImpl(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(tmp.newFolder(), "onboarding.preferences_pb")
        },
    )

    @Test
    fun par_defaut_onboarding_non_vu() = runTest {
        val repo = newRepository()
        assertFalse("Au premier lancement, l'onboarding n'est pas vu", repo.onboardingSeen.first())
    }

    @Test
    fun apres_setOnboardingSeen_il_est_vu() = runTest {
        val repo = newRepository()
        repo.setOnboardingSeen()
        assertTrue("Après l'avoir marqué, l'onboarding est vu", repo.onboardingSeen.first())
    }
}
