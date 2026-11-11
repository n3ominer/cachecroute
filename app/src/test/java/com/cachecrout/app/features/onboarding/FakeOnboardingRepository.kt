package com.cachecrout.app.features.onboarding

import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Faux repository écrit à la main (pas de framework de mocking : plus simple à lire).
 * Sert aux tests de `RootViewModel`.
 */
class FakeOnboardingRepository(seen: Boolean = false) : OnboardingRepository {
    private val state = MutableStateFlow(seen)
    override val onboardingSeen: Flow<Boolean> = state.asStateFlow()
    override suspend fun setOnboardingSeen() {
        state.value = true
    }
}
