package com.cachecrout.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.FullShape

/**
 * Puce de filtre (catégories, « Bas », « Épuisés ») : hauteur 40 dp, forme pleine, libellé labelMedium.
 * Sélectionnée : primary / onPrimary, gras. Non sélectionnée : contour outline 1,5 dp, onBackground.
 * `dotColor` : pastille 8 dp devant le libellé (warning pour « Bas », error pour « Épuisés »).
 * `count` : compteur en gras après le libellé.
 * La rangée de puces défile horizontalement (LazyRow, gap 8 dp, padding horizontal 16 dp) ; hauteur de rangée 48 dp
 * pour respecter la zone tactile.
 */
@Composable
fun CcFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    dotColor: Color? = null,
) {
    val cs = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(Dimens.chipHeight),
        shape = FullShape,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dotColor != null) {
                    Box(Modifier.size(8.dp).background(dotColor, CircleShape))
                    Box(Modifier.size(6.dp))
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                    modifier = Modifier.padding(horizontal = 0.dp),
                )
                if (count != null) {
                    Box(Modifier.size(6.dp))
                    Text(count.toString(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent, labelColor = cs.onBackground,
            selectedContainerColor = cs.primary, selectedLabelColor = cs.onPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = cs.outline, selectedBorderColor = cs.primary,
            borderWidth = 1.5.dp, selectedBorderWidth = 1.5.dp,
        ),
    )
}

/** Petit tag informatif non interactif : « Admin », « Membre », « Urgent ». Hauteur 24 dp, forme pleine, labelSmall. */
@Composable
fun CcTag(text: String, container: Color, content: Color, modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null) {
    Row(
        modifier = modifier.height(24.dp).background(container, FullShape).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) { leading(); Box(Modifier.size(4.dp)) }
        Text(text, style = MaterialTheme.typography.labelSmall, color = content)
    }
}

@Composable fun AdminTag(text: String, leading: (@Composable () -> Unit)? = null) =
    CcTag(text, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, leading = leading)
@Composable fun MemberTag(text: String) =
    CcTag(text, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant)
@Composable fun UrgentTag(text: String) =
    CcTag(text, MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
