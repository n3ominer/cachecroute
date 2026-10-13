package com.cachecrout.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Échelle d'espacement : 4 / 8 / 16 / 24 / 32, avec un pas de 12 dp toléré (gap interne des lignes). */
object Spacing {
    val xs: Dp = 4.dp     // icône ↔ texte, badges
    val sm: Dp = 8.dp     // entre puces, marge verticale entre cartes
    val smPlus: Dp = 12.dp // gap interne des lignes
    val md: Dp = 16.dp    // marge d'écran, padding de carte
    val lg: Dp = 24.dp    // marges des écrans d'auth et d'onboarding
    val xl: Dp = 32.dp    // grands blocs, haut d'un écran vide
}

/** Dimensions récurrentes (dp). Toute zone tactile ≥ 48 × 48 dp. */
object Dimens {
    val touchTarget = 48.dp
    val screenMargin = 16.dp
    val authMargin = 24.dp

    val buttonHeight = 52.dp
    val buttonHeightHero = 56.dp      // CTA plein écran (onboarding, création, valider)
    val buttonHeightDialog = 48.dp
    val fieldHeight = 56.dp
    val fabHeight = 56.dp
    val chipHeight = 40.dp            // dans une rangée de 48 dp
    val searchBarHeight = 52.dp
    val quickAddHeight = 52.dp

    val topBarHeight = 88.dp          // 24 dp d'inset haut inclus (voir HANDOFF-UI § edge-to-edge)
    val navBarHeight = 80.dp
    val navIndicatorWidth = 64.dp
    val navIndicatorHeight = 32.dp

    val stockRow = 64.dp
    val shoppingRow = 60.dp
    val settingsRow = 56.dp
    val memberRow = 72.dp
    val groupHeader = 40.dp
    val categoryDisc = 40.dp

    val pinTileWidth = 64.dp
    val pinTileHeight = 80.dp
    val keypadKeyHeight = 68.dp

    val illustrationScene = 232.dp    // états vides / erreurs : 224–240
    val illustrationOnboarding = 312.dp
    val illustrationObject = 132.dp   // objets sur les cartes de choix de maison
}
