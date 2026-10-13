package com.cachecrout.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Elevation
import com.cachecrout.app.ui.theme.ccShadow

/**
 * Ligne de la liste de courses (60 dp, rayon medium).
 *  - À acheter : fond surfaceContainerLow + ombre niveau 1, nom titleMedium onBackground.
 *  - Pris      : fond surfaceVariant, PAS d'ombre, nom barré en onSurfaceVariant.
 * Case à cocher personnalisée 26 dp (rayon 8) dans une zone tactile 48 dp : contour outline 2 dp, cochée = primary + coche onPrimary.
 * La LIGNE ENTIÈRE est cochable (toggleable, Role.Checkbox) ; le lecteur d'écran annonce « nom, coché / non coché ».
 * `urgent` : tag « Urgent » (errorContainer) — article épuisé ajouté automatiquement.
 * `quantityLabel` : « 1 kg », « 6 »… en labelMedium onSurfaceVariant, aligné à droite.
 */
@Composable
fun ShoppingRow(
    name: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    quantityLabel: String? = null,
    urgent: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp)
            .then(if (checked) Modifier else Modifier.ccShadow(Elevation.card, shape))
            .background(if (checked) cs.surfaceVariant else cs.surfaceContainerLow, shape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .heightIn(min = Dimens.shoppingRow)
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(Dimens.touchTarget), contentAlignment = Alignment.Center) { CcCheckbox(checked) }
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium.copy(textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None),
                color = if (checked) cs.onSurfaceVariant else cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (urgent) { UrgentTag(stringResource(R.string.tag_urgent)); Spacer(Modifier.width(8.dp)) }
        if (quantityLabel != null) {
            Text(quantityLabel, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(end = 12.dp))
        } else Spacer(Modifier.width(12.dp))
    }
}

/** Case à cocher visuelle 26 dp. L'interaction est portée par la ligne (toggleable), pas par ce composant. */
@Composable
fun CcCheckbox(checked: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    if (checked) {
        Box(modifier.size(26.dp).background(cs.primary, shape), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_check), null, tint = cs.onPrimary, modifier = Modifier.size(18.dp))
        }
    } else {
        Box(modifier.size(26.dp).border(2.dp, cs.outline, shape))
    }
}

/**
 * En-tête de section de la liste (« À acheter 4 », « Déjà pris 2 »).
 * Variante repliable (« Déjà pris ») : ajouter un CcIconButton chevron (ic_chevron_up / ic_chevron_down, 48 × 36 dp) en fin de ligne.
 */
@Composable
fun ShoppingHeader(title: String, count: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().heightIn(min = 36.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 24.sp), color = cs.onBackground)
        Spacer(Modifier.width(8.dp))
        Text(
            count.toString(), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant,
            modifier = Modifier.background(cs.surfaceVariant, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
