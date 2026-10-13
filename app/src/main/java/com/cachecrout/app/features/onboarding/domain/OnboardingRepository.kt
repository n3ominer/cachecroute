package com.cachecrout.app.features.onboarding.domain

import kotlinx.coroutines.flow.Flow

/**
 * Mémorise si l'utilisateur a déjà vu l'onboarding.
 *
 * PÉDAGO : l'interface vit dans `domain` (pur Kotlin, pas d'Android) ; l'implémentation
 * (DataStore) vit dans `data`. Le reste de l'app ne dépend que de cette interface — on peut
 * donc la remplacer par un faux dans les tests.
 */
interface OnboardingRepository {
    /** Émet `true` une fois l'onboarding terminé. */
    val onboardingSeen: Flow<Boolean>

    /** Marque l'onboarding comme vu (persisté). */
    suspend fun setOnboardingSeen()
}
