package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.CacheCroutText
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Elevation
import com.cachecrout.app.ui.theme.FullShape

/**
 * Grande barre supérieure des 4 onglets : titre headlineLarge (serif 32/40), sous-titre bodyMedium
 * onSurfaceVariant (« Coloc des Lilas · 4 membres »), contenu de fin optionnel (pile d'avatars 36 dp).
 * Hauteur utile 64 dp SOUS la barre d'état (la maquette compte 24 dp d'inset système dans ses 88 dp) : on utilise
 * statusBarsPadding(), pas un padding fixe. Fond = background, aucune ombre, aucun défilement collant.
 */
@Composable
fun CcLargeTopBar(title: String, subtitle: String?, modifier: Modifier = Modifier, trailing: (@Composable RowScope.() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) trailing()
    }
}

/**
 * Barre supérieure des écrans secondaires (Détail, Membres, Créer/Rejoindre une maison) : retour 48 dp + titre titleLarge
 * (serif 22/28, 20 sp sur le détail d'article pour les noms longs), actions de fin (icônes 48 dp).
 */
@Composable
fun CcSmallTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    @DrawableRes navigationIcon: Int = R.drawable.ic_arrow_back,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().statusBarsPadding().height(64.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            CcIconButton(navigationIcon, stringResource(R.string.action_back), onClick = onBack, tint = cs.onBackground)
        }
        Text(
            title, style = MaterialTheme.typography.titleLarge, color = cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = if (onBack != null) 4.dp else 16.dp),
        )
        actions()
    }
}

/** Les quatre onglets. Jamais plus. */
enum class MainTab(@DrawableRes val icon: Int, @StringRes val labelRes: Int) {
    Stock(R.drawable.ic_stock, R.string.tab_stock),
    Courses(R.drawable.ic_cart, R.string.tab_courses),
    Chat(R.drawable.ic_chat, R.string.tab_chat),
    Reglages(R.drawable.ic_tune, R.string.tab_settings),
}

/**
 * Bottom navigation : NavigationBar 80 dp, fond surfaceContainer, sans élévation tonale.
 * Actif : indicateur secondaryContainer 64 × 32 dp, icône onSecondaryContainer, libellé labelSmall Bold onBackground.
 * Inactif : icône + libellé onSurfaceVariant (libellé Medium).
 * Badge Courses : nombre d'articles à acheter (error / onError, 18 dp min, « 99+ » au-delà, masqué à 0).
 * Pastille Chat : point 10 dp error tant qu'un message est non lu.
 */
@Composable
fun CcNavigationBar(selected: MainTab, onSelect: (MainTab) -> Unit, shoppingCount: Int, chatUnread: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    NavigationBar(modifier = modifier, containerColor = cs.surfaceContainer, tonalElevation = 0.dp) {
        MainTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val label = stringResource(tab.labelRes)
            val badgeText = if (shoppingCount > 99) "99+" else shoppingCount.toString()
            val badgeDescription = if (tab == MainTab.Courses && shoppingCount > 0) stringResource(R.string.a11y_courses_badge, shoppingCount) else null
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(tab) },
                icon = {
                    val painter = painterResource(tab.icon)
                    when {
                        tab == MainTab.Courses && shoppingCount > 0 -> BadgedBox(badge = {
                            Badge(containerColor = cs.error, contentColor = cs.onError) { Text(badgeText, style = CacheCroutText.badge) }
                        }) { Icon(painter, contentDescription = null, modifier = Modifier.size(24.dp)) }
                        tab == MainTab.Chat && chatUnread -> BadgedBox(badge = { Badge(containerColor = cs.error, modifier = Modifier.size(10.dp)) }) {
                            Icon(painter, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                        else -> Icon(painter, contentDescription = null, modifier = Modifier.size(24.dp))
                    }
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = cs.secondaryContainer,
                    selectedIconColor = cs.onSecondaryContainer, selectedTextColor = cs.onBackground,
                    unselectedIconColor = cs.onSurfaceVariant, unselectedTextColor = cs.onSurfaceVariant,
                ),
                modifier = if (badgeDescription != null) Modifier.semantics { contentDescription = "$label, $badgeDescription" } else Modifier,
            )
        }
    }
}

/**
 * FAB étendu « Ajouter » du Stock : primary / onPrimary, 56 dp, forme pleine, ombre niveau 2 (6 dp).
 * Se contracte en FAB rond 56 dp quand la liste défile vers le bas (expanded = false), se redéploie vers le haut.
 * Marge 16 dp du bord droit, 16 dp au-dessus de la bottom navigation ; relevé de 64 dp quand un snackbar est visible.
 */
@Composable
fun AddItemFab(expanded: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        onClick = onClick,
        expanded = expanded,
        modifier = modifier.height(Dimens.fabHeight),
        shape = FullShape,
        containerColor = cs.primary, contentColor = cs.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = Elevation.fab, pressedElevation = Elevation.fab),
        icon = { Icon(painterResource(R.drawable.ic_plus), contentDescription = null, modifier = Modifier.size(24.dp)) },
        text = { Text(stringResource(R.string.action_add), style = MaterialTheme.typography.labelLarge) },
    )
}
