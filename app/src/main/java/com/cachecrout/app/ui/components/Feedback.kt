package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Motion
import com.cachecrout.app.ui.theme.SnackbarShape
import com.cachecrout.app.ui.theme.cacheCrout
import com.cachecrout.app.ui.theme.useReducedMotion

/**
 * Bandeau « Hors ligne » : warningContainer / onWarningContainer, rayon 16 dp, min 56 dp, icône wifi_off 24 dp + 2 lignes.
 * Posé AU-DESSUS de la liste (hors du défilement), marge horizontale 16 dp. Annoncé poliment (liveRegion).
 * Les modifications faites hors ligne restent visibles dans l'UI et sont synchronisées au retour du réseau.
 */
@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    val x = MaterialTheme.cacheCrout
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            .background(x.warningContainer, RoundedCornerShape(16.dp))
            .heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(R.drawable.ic_wifi_off), null, tint = x.onWarningContainer, modifier = Modifier.size(24.dp))
        Text(stringResource(R.string.offline_banner), style = MaterialTheme.typography.bodyMedium, color = x.onWarningContainer)
    }
}

/** Carte d'erreur globale d'un formulaire (« Email ou mot de passe incorrect ») : errorContainer, rayon 16 dp, icône alerte, role alert. */
@Composable
fun ErrorCard(message: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().background(cs.errorContainer, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(R.drawable.ic_alert), null, tint = cs.onErrorContainer, modifier = Modifier.size(24.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = cs.onErrorContainer)
    }
}

/**
 * Snackbar : inverseSurface / inverseOnSurface, action inversePrimary (bouton 48 dp de haut), rayon 16 dp, min 56 dp, 4 s.
 * À placer dans le Scaffold via snackbarHost = { CcSnackbarHost(state) }. Au-dessus de la bottom navigation (marge 8 dp).
 * Quand un FAB est visible, le monter de 64 dp (voir HANDOFF-UI : le FAB « relève » au-dessus du snackbar).
 */
@Composable
fun CcSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier.padding(horizontal = 16.dp)) { data: SnackbarData ->
        val cs = MaterialTheme.colorScheme
        Snackbar(
            snackbarData = data, shape = SnackbarShape,
            containerColor = cs.inverseSurface, contentColor = cs.inverseOnSurface, actionColor = cs.inversePrimary,
        )
    }
}

/**
 * État vide / erreur plein écran : illustration 224–240 dp, titre headlineSmall (serif 24/32, centré), texte bodyLarge
 * onSurfaceVariant (max 290 dp), un seul bouton. Vide → CcButton Primary ; erreur → Tonal + icône refresh.
 * `illustration` : une des ill_* (drawable-night géré automatiquement).
 */
@Composable
fun StateMessage(
    @DrawableRes illustration: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionKind: CcButtonKind = CcButtonKind.Primary,
    @DrawableRes actionIcon: Int? = null,
    onAction: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Illustration(illustration, size = Dimens.illustrationScene)
        Spacer(Modifier.size(8.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = cs.onBackground, textAlign = TextAlign.Center)
        Spacer(Modifier.size(8.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 290.dp))
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.size(24.dp))
            CcButton(actionLabel, onAction, kind = actionKind, icon = actionIcon, horizontalPadding = 28.dp)
        }
    }
}

/**
 * Effet skeleton : dégradé horizontal skeleton → skeletonHighlight → skeleton qui balaie, 1,2 s linéaire en boucle.
 * Avec « Supprimer les animations » : aplat `skeleton`, sans balayage. Jamais de spinner plein écran.
 */
fun Modifier.shimmer(): Modifier = composed {
    val x = MaterialTheme.cacheCrout
    if (useReducedMotion()) {
        background(x.skeleton)
    } else {
        val t = rememberInfiniteTransition(label = "shimmer").animateFloat(
            initialValue = -1f, targetValue = 2f,
            animationSpec = infiniteRepeatable(tween(Motion.Shimmer, easing = Motion.ShimmerEasing), RepeatMode.Restart), label = "shimmerX",
        )
        background(
            Brush.horizontalGradient(
                colors = listOf(x.skeleton, x.skeletonHighlight, x.skeleton),
                startX = t.value * 600f, endX = t.value * 600f + 600f,
            ),
        )
    }
}

/** Skeleton d'une carte d'article (mêmes gabarits que StockItemCard : 64 dp, disque 40, 2 barres, pastille, bouton rond). */
@Composable
fun StockItemSkeleton(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            .background(cs.surfaceContainerLow, MaterialTheme.shapes.medium).heightIn(min = Dimens.stockRow)
            .padding(start = 12.dp, end = 8.dp).semantics { },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).shimmerClip(CircleShape))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth(0.72f).height(14.dp).shimmerClip(RoundedCornerShape(7.dp)))
            Box(Modifier.fillMaxWidth(0.45f).height(10.dp).shimmerClip(RoundedCornerShape(5.dp)))
        }
        Box(Modifier.size(44.dp, 36.dp).shimmerClip(RoundedCornerShape(12.dp)))
        Box(Modifier.size(48.dp).shimmerClip(CircleShape))
    }
}

private fun Modifier.shimmerClip(shape: Shape): Modifier =
    this.then(Modifier.clip(shape)).shimmer()

/**
 * Secousse d'erreur (code invalide, champ refusé) : 3 allers-retours de ±6 dp en 240 ms, déclenchée à chaque
 * incrément de `trigger`. Sans animation si « Supprimer les animations » est actif (l'état d'erreur reste coloré).
 */
fun Modifier.errorShake(trigger: Int): Modifier = composed {
    val offset = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    val reduced = useReducedMotion()
    androidx.compose.runtime.LaunchedEffect(trigger) {
        if (trigger > 0 && !reduced) {
            repeat(3) {
                offset.animateTo(-6f, tween(40))
                offset.animateTo(6f, tween(40))
            }
            offset.animateTo(0f, tween(0))
        }
    }
    graphicsLayer { translationX = offset.value * density }
}
