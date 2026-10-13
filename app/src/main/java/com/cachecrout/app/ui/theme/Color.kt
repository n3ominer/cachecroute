package com.cachecrout.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * Palette « Fournil ». SOURCE DE VÉRITÉ : design-tokens.json (mêmes valeurs).
 * Règle d'or : aucun composant n'écrit de couleur en dur. Il lit MaterialTheme.colorScheme.* ou
 * MaterialTheme.cacheCrout.* (rôles étendus ci-dessous).
 * Nécessite androidx.compose.material3 >= 1.2.0 (rôles surfaceContainer*).
 */

@Immutable
data class CacheCroutColors(
    val success: Color, val onSuccess: Color, val successContainer: Color, val onSuccessContainer: Color,
    val warning: Color, val onWarning: Color, val warningContainer: Color, val onWarningContainer: Color,
    /** Disque teinté derrière les illustrations (Stock vide, erreurs, onboarding). */
    val halo: Color,
    val skeleton: Color, val skeletonHighlight: Color,
    /** Teinte des ombres de cartes : brun chaud en clair, noir en sombre. */
    val shadowTint: Color,
)

val CacheCroutLightColorScheme = lightColorScheme(
    primary = Color(0xFFA5401A), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC8), onPrimaryContainer = Color(0xFF6B2308),
    inversePrimary = Color(0xFFFFB690),
    secondary = Color(0xFF566B2E), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE8BC), onSecondaryContainer = Color(0xFF26330A),
    tertiary = Color(0xFF8A5A00), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE0A6), onTertiaryContainer = Color(0xFF4A3000),
    background = Color(0xFFFFF8EE), onBackground = Color(0xFF2B1E14),
    surface = Color(0xFFFFF8EE), onSurface = Color(0xFF2B1E14),
    surfaceVariant = Color(0xFFF3E7D3), onSurfaceVariant = Color(0xFF65533F),
    surfaceTint = Color.Transparent, // pas de voile tonal : les niveaux sont portés par surfaceContainer*
    inverseSurface = Color(0xFF3A2A1E), inverseOnSurface = Color(0xFFFFF3E4),
    error = Color(0xFFB3261E), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFADAD5), onErrorContainer = Color(0xFF5C0E0A),
    outline = Color(0xFF8C7B67), outlineVariant = Color(0xFFE6D6BC),
    scrim = Color(0xFF2B1E14),
    surfaceBright = Color(0xFFFFF8EE), surfaceDim = Color(0xFFEADCC8),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFDF8),
    surfaceContainer = Color(0xFFF8EBD8), surfaceContainerHigh = Color(0xFFF3E7D3),
    surfaceContainerHighest = Color(0xFFEBDCC4),
)

val CacheCroutDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB690), onPrimary = Color(0xFF552000),
    primaryContainer = Color(0xFF6E2A0B), onPrimaryContainer = Color(0xFFFFDCC8),
    inversePrimary = Color(0xFF8A3413),
    secondary = Color(0xFFBFD48C), onSecondary = Color(0xFF2A3800),
    secondaryContainer = Color(0xFF3F4F1E), onSecondaryContainer = Color(0xFFDDE8BC),
    tertiary = Color(0xFFF2C36A), onTertiary = Color(0xFF432C00),
    tertiaryContainer = Color(0xFF5A3E00), onTertiaryContainer = Color(0xFFFFE0A6),
    background = Color(0xFF1F1712), onBackground = Color(0xFFF5E9D9),
    surface = Color(0xFF1F1712), onSurface = Color(0xFFF5E9D9),
    surfaceVariant = Color(0xFF3A2E24), onSurfaceVariant = Color(0xFFCDBBA5),
    surfaceTint = Color.Transparent, // pas de voile tonal : les niveaux sont portés par surfaceContainer*
    inverseSurface = Color(0xFFF1E3D0), inverseOnSurface = Color(0xFF2A1F17),
    error = Color(0xFFFFB4AB), onError = Color(0xFF5C0E0A),
    errorContainer = Color(0xFF6B1A15), onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF9C8B78), outlineVariant = Color(0xFF4A3B2E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF45372B), surfaceDim = Color(0xFF1F1712),
    surfaceContainerLowest = Color(0xFF170F0B), surfaceContainerLow = Color(0xFF2A2019),
    surfaceContainer = Color(0xFF30251C), surfaceContainerHigh = Color(0xFF3A2E24),
    surfaceContainerHighest = Color(0xFF45372B),
)

val CacheCroutLightExtended = CacheCroutColors(
    success = Color(0xFF2F6B35), onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD9EDCF), onSuccessContainer = Color(0xFF1A3D1E),
    warning = Color(0xFF9A5B00), onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFDE3B4), onWarningContainer = Color(0xFF5A3400),
    halo = Color(0xFFFBE6C8),
    skeleton = Color(0xFFEFE0C8), skeletonHighlight = Color(0xFFF6EBD8),
    shadowTint = Color(0xFF6B3C14),
)

val CacheCroutDarkExtended = CacheCroutColors(
    success = Color(0xFF9BD49A), onSuccess = Color(0xFF0F2E14),
    successContainer = Color(0xFF24421F), onSuccessContainer = Color(0xFFD3EFC9),
    warning = Color(0xFFF2C36A), onWarning = Color(0xFF432C00),
    warningContainer = Color(0xFF4D3600), onWarningContainer = Color(0xFFFDE3B4),
    halo = Color(0xFF3A2C21),
    skeleton = Color(0xFF33271E), skeletonHighlight = Color(0xFF3F3227),
    shadowTint = Color.Black,
)

val LocalCacheCroutColors = staticCompositionLocalOf { CacheCroutLightExtended }

/** Opacité du voile derrière dialogues et bottom sheets : scrim.copy(alpha = ...). */
const val ScrimAlphaLight = 0.45f
const val ScrimAlphaDark = 0.60f

/** Rôles de la palette pour les catégories d'article (voir CategoryDisc). */
enum class ItemCategory { Frais, Epicerie, Boissons, Surgeles, Autre }
