package com.cachecrout.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/*
 * Mouvement : sobre, court, jamais décoratif. Les easings et durées suivent Material 3.
 * Respect de « Supprimer les animations » : useReducedMotion() → remplacer les transitions par un fondu
 * de 100 ms ou un changement immédiat (voir HANDOFF-UI § Animations).
 */
object Motion {
    const val Short1 = 100   // fondu, changement d'état d'un contrôle
    const val Short3 = 200   // dialogue, snackbar, rebond de quantité
    const val Medium1 = 250  // apparition d'une ligne, sheet
    const val Medium2 = 300  // transition d'écran (axe X), splash
    const val Long1 = 400    // héros de succès, illustration d'onboarding
    const val Shimmer = 1200 // skeleton, boucle linéaire

    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Default: Easing = FastOutSlowInEasing
    val ShimmerEasing: Easing = LinearEasing

    fun <T> standard(durationMs: Int = Medium1) = tween<T>(durationMillis = durationMs, easing = Standard)
    fun <T> enter(durationMs: Int = Medium2) = tween<T>(durationMillis = durationMs, easing = EmphasizedDecelerate)
    fun <T> exit(durationMs: Int = Short3) = tween<T>(durationMillis = durationMs, easing = EmphasizedAccelerate)
}

/** Vrai quand l'utilisateur a coupé les animations système (échelle de durée = 0). */
@Composable
fun useReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}
