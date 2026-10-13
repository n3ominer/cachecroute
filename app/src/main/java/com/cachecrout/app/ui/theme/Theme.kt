package com.cachecrout.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Réglage « Thème » (Réglages > Apparence). À persister (DataStore) : voir HANDOFF-UI § Thème. */
enum class ThemeMode { System, Light, Dark }

/** Accès aux rôles étendus : MaterialTheme.cacheCrout.success, .warningContainer, .halo… */
val MaterialTheme.cacheCrout: CacheCroutColors
    @Composable @ReadOnlyComposable get() = LocalCacheCroutColors.current

/**
 * Point d'entrée UI. À placer à la racine de setContent { }.
 *
 * @param themeMode         Système / Clair / Sombre (réglage utilisateur).
 * @param dynamicColor      « Couleurs dynamiques » (Android 12+). Désactivé par défaut : la marque Fournil est
 *                          volontairement chaude. Quand il est actif, seules les couleurs M3 changent ;
 *                          success/warning restent ceux de la palette et le halo suit surfaceContainerHigh.
 */
@Composable
fun CacheCroutTheme(
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val scheme: ColorScheme = when {
        useDynamic && dark -> dynamicDarkColorScheme(context)
        useDynamic -> dynamicLightColorScheme(context)
        dark -> CacheCroutDarkColorScheme
        else -> CacheCroutLightColorScheme
    }
    val extended = remember(dark, useDynamic, scheme) {
        val base = if (dark) CacheCroutDarkExtended else CacheCroutLightExtended
        if (useDynamic) base.copy(halo = scheme.surfaceContainerHigh) else base
    }

    // Edge-to-edge : icônes de barre d'état sombres sur fond clair, et inversement.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalCacheCroutColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = CacheCroutTypography,
            shapes = CacheCroutShapes,
            content = content,
        )
    }
}
