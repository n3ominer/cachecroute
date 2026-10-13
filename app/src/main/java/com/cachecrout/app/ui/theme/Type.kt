package com.cachecrout.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cachecrout.app.R

/*
 * Deux familles :
 *  - Young Serif (une seule graisse, Regular) : titres, quantités, chiffres du code, moments de marque.
 *  - Hanken Grotesk 400/500/600/700 : tout le reste (texte, libellés, boutons).
 *
 * IMPORTANT : Young Serif a des chiffres « elzéviriens » par défaut (4, 7, 9 descendent sous la ligne de base).
 * Tout style serif active donc les chiffres alignés : fontFeatureSettings = "lnum". Ne jamais l'oublier
 * quand on crée un nouveau TextStyle en Young Serif.
 *
 * Les fichiers .ttf fournis sont un sous-ensemble latin (suffisant pour le français et l'anglais).
 * Pour d'autres langues, remplacer par les polices complètes ou passer par le Downloadable Fonts provider.
 */

val YoungSerif = FontFamily(Font(R.font.young_serif_regular, FontWeight.Normal))

val HankenGrotesk = FontFamily(
    Font(R.font.hanken_grotesk_regular, FontWeight.Normal),
    Font(R.font.hanken_grotesk_medium, FontWeight.Medium),
    Font(R.font.hanken_grotesk_semibold, FontWeight.SemiBold),
    Font(R.font.hanken_grotesk_bold, FontWeight.Bold),
)

private fun serif(size: Int, line: Int) = TextStyle(
    fontFamily = YoungSerif,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = "lnum",
)

private fun sans(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = HankenGrotesk,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
)

/** Échelle Material 3 complète. Interlettrage 0 partout (les valeurs M3 par défaut sont écrasées). */
val CacheCroutTypography = Typography(
    displayLarge = serif(57, 64),
    displayMedium = serif(45, 52),
    displaySmall = serif(36, 44),
    headlineLarge = serif(32, 40),
    headlineMedium = serif(28, 36),
    headlineSmall = serif(24, 32),
    titleLarge = serif(22, 28),
    titleMedium = sans(16, 24, FontWeight.SemiBold),
    titleSmall = sans(14, 20, FontWeight.Bold),
    bodyLarge = sans(16, 24, FontWeight.Normal),
    bodyMedium = sans(14, 20, FontWeight.Normal),
    bodySmall = sans(12, 16, FontWeight.Normal),
    labelLarge = sans(16, 24, FontWeight.Bold),      // boutons
    labelMedium = sans(14, 20, FontWeight.SemiBold), // puces, tags
    labelSmall = sans(12, 16, FontWeight.Bold),      // libellés de navigation, pastilles
)

/** Styles hors échelle M3, propres à CacheCrout. */
object CacheCroutText {
    /** Quantité géante du détail d'article. */
    val numeralHero = serif(64, 68)
    /** Chiffre d'une tuile du code d'invitation (64 × 80 dp). */
    val pinDigit = serif(44, 52)
    /** Chiffre d'une touche du pavé numérique. */
    val keypadDigit = serif(30, 36)
    /** Quantité d'une carte de stock (22/26, serif). */
    val quantity = serif(22, 26)
    /** Texte du badge Courses (11 sp Bold). */
    val badge = sans(11, 18, FontWeight.Bold)
    /** Nom de marque « CacheCrout » dans le bandeau d'authentification (28/34). */
    val wordmark = serif(28, 34)
    val wordmarkSplash = serif(44, 52)
}
