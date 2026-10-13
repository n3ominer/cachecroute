package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.CacheCroutText
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Elevation
import com.cachecrout.app.ui.theme.FullShape
import com.cachecrout.app.ui.theme.ItemCategory
import com.cachecrout.app.ui.theme.cacheCrout
import com.cachecrout.app.ui.theme.ccShadow

/** Niveau d'un article : normal, sous le seuil d'alerte, épuisé. */
enum class StockLevel { Ok, Low, Out }

/** Couleurs d'une catégorie (rôles, jamais d'hexadécimal) : fond du disque et couleur de l'icône. */
@Composable
private fun categoryColors(c: ItemCategory): Pair<Color, Color> {
    val cs = MaterialTheme.colorScheme
    return when (c) {
        ItemCategory.Frais -> cs.secondaryContainer to cs.onSecondaryContainer
        ItemCategory.Epicerie -> cs.primaryContainer to cs.onPrimaryContainer
        ItemCategory.Boissons -> cs.tertiaryContainer to cs.onTertiaryContainer
        ItemCategory.Surgeles, ItemCategory.Autre -> cs.surfaceContainerHighest to cs.onSurfaceVariant
    }
}

@DrawableRes
fun ItemCategory.iconRes(): Int = when (this) {
    ItemCategory.Frais -> R.drawable.ic_cat_frais
    ItemCategory.Epicerie -> R.drawable.ic_cat_epicerie
    ItemCategory.Boissons -> R.drawable.ic_cat_boissons
    ItemCategory.Surgeles -> R.drawable.ic_cat_surgeles
    ItemCategory.Autre -> R.drawable.ic_cat_autre
}

/** Disque de catégorie 40 dp, icône 22 dp. `off = true` (article épuisé) : fond background, icône onSurfaceVariant. */
@Composable
fun CategoryDisc(category: ItemCategory, modifier: Modifier = Modifier, size: Dp = Dimens.categoryDisc, off: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val (bg, fg) = if (off) cs.background to cs.onSurfaceVariant else categoryColors(category)
    Box(modifier.size(size).background(bg, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(category.iconRes()), contentDescription = null, tint = fg, modifier = Modifier.size(size * 0.55f))
    }
}

/**
 * Carte d'article du stock (64 dp, rayon medium, surfaceContainerLow + ombre niveau 1).
 *
 * Composition : disque de catégorie · nom (titleMedium) + sous-ligne (bodySmall) · quantité + unité · bouton « − » 48 dp.
 *  - Ok  : quantité en serif 22/26 onBackground, unité onSurfaceVariant ; sous-ligne onSurfaceVariant (« Alerte sous 2 »).
 *  - Low : quantité dans une pastille warningContainer / onWarningContainer ; sous-ligne warning avec icône alerte 14 dp.
 *  - Out : fond surfaceVariant SANS ombre, disque « off », pastille « Épuisé » errorContainer, sous-ligne success avec
 *          coche (« Dans les courses »), bouton « − » désactivé (contour pointillé outline).
 * Toute la carte ouvre le détail ; « − » consomme 1 unité (annulable via snackbar).
 */
@Composable
fun StockItemCard(
    name: String,
    subtitle: String,
    quantity: Int,
    unit: String,
    category: ItemCategory,
    level: StockLevel,
    onClick: () -> Unit,
    onConsume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val x = MaterialTheme.cacheCrout
    val shape = MaterialTheme.shapes.medium
    val out = level == StockLevel.Out
    val bg = if (out) cs.surfaceVariant else cs.surfaceContainerLow
    val consumeDescription = if (out) stringResource(R.string.a11y_item_out, name) else stringResource(R.string.a11y_consume_one, name)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .then(if (out) Modifier else Modifier.ccShadow(Elevation.card, shape))
            .background(bg, shape)
            .clickable(onClick = onClick)
            .heightIn(min = Dimens.stockRow)
            .padding(start = 12.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CategoryDisc(category, off = out)
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = if (out) cs.onSurfaceVariant else cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (level) {
                    StockLevel.Low -> {
                        Icon(painterResource(R.drawable.ic_alert), null, tint = x.warning, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = x.warning)
                    }
                    StockLevel.Out -> {
                        Icon(painterResource(R.drawable.ic_check), null, tint = x.success, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = x.success)
                    }
                    StockLevel.Ok -> Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
        }
        QuantityBadge(quantity, unit, level)
        ConsumeButton(enabled = !out, description = consumeDescription, onClick = onConsume)
    }
}

/** Quantité + unité. Voir StockItemCard pour les trois variantes. */
@Composable
fun QuantityBadge(quantity: Int, unit: String, level: StockLevel, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val x = MaterialTheme.cacheCrout
    when (level) {
        StockLevel.Out -> Text(
            stringResource(R.string.stock_out),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = cs.onErrorContainer,
            modifier = modifier.background(cs.errorContainer, FullShape).padding(horizontal = 12.dp, vertical = 5.dp),
        )
        else -> {
            val low = level == StockLevel.Low
            Column(
                modifier = modifier
                    .then(if (low) Modifier.background(x.warningContainer, RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 3.dp) else Modifier.width(52.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(quantity.toString(), style = CacheCroutText.quantity, color = if (low) x.onWarningContainer else cs.onBackground, textAlign = TextAlign.Center)
                Text(unit, style = MaterialTheme.typography.bodySmall, color = if (low) x.onWarningContainer else cs.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

/** Bouton « − » 48 dp rond. Actif : primaryContainer / onPrimaryContainer. Désactivé (épuisé) : contour pointillé outline. */
@Composable
fun ConsumeButton(enabled: Boolean, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dashColor = cs.outline
    Box(
        modifier = modifier
            .size(Dimens.touchTarget)
            .then(
                if (enabled) Modifier.background(cs.primaryContainer, CircleShape).clickable(onClick = onClick)
                else Modifier.drawBehind {
                    drawCircle(
                        color = dashColor, radius = size.minDimension / 2 - 1.5.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                    )
                },
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_minus), contentDescription = null,
            tint = if (enabled) cs.onPrimaryContainer else cs.outline, modifier = Modifier.size(24.dp),
        )
    }
}

/** En-tête de groupe (« Frais 3 ») : 40 dp, titre serif 18/24 + compteur en pastille surfaceVariant. */
@Composable
fun GroupHeader(title: String, count: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.groupHeader).padding(horizontal = 20.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 24.sp), color = cs.onBackground)
        Text(
            count.toString(), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant,
            modifier = Modifier.background(cs.surfaceVariant, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
