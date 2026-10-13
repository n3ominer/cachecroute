package com.cachecrout.app.features.onboarding.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation DataStore (Preferences) du drapeau « onboarding vu ».
 *
 * PÉDAGO : DataStore remplace SharedPreferences. On lit via un `Flow` (réactif) et on écrit via
 * `edit { }` (suspend). On reçoit le `DataStore` par injection (Hilt) plutôt que de le créer ici :
 * c'est ce qui rend ce repository testable avec un DataStore temporaire.
 */
class OnboardingRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : OnboardingRepository {

    override val onboardingSeen: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_SEEN] ?: false }

    override suspend fun setOnboardingSeen() {
        dataStore.edit { prefs -> prefs[KEY_SEEN] = true }
    }

    private companion object {
        val KEY_SEEN = booleanPreferencesKey("onboarding_seen")
    }
}
