package com.cachecrout.app.features.house.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcLargeTopBar
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Spacing

/** Écran 07 — choix : créer ou rejoindre une maison (deux cartes héros). */
@Composable
fun HouseChoiceScreen(onCreate: () -> Unit, onJoin: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        CcLargeTopBar(
            title = stringResource(R.string.house_welcome_title),
            subtitle = stringResource(R.string.house_welcome_subtitle),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            HeroCard(
                title = stringResource(R.string.house_create_card_title),
                body = stringResource(R.string.house_create_card_body),
                illustration = R.drawable.obj_maison,
                container = MaterialTheme.colorScheme.primaryContainer,
                onContainer = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onCreate,
            )
            HeroCard(
                title = stringResource(R.string.house_join_card_title),
                body = stringResource(R.string.house_join_card_body),
                illustration = R.drawable.obj_porte,
                container = MaterialTheme.colorScheme.secondaryContainer,
                onContainer = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = onJoin,
            )
            Text(
                text = stringResource(R.string.house_footnote),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
            )
        }
    }
}

@Composable
private fun HeroCard(
    title: String,
    body: String,
    illustration: Int,
    container: Color,
    onContainer: Color,
    onClick: () -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(232.dp)
            .background(container, shape)
            .clickable(onClick = onClick)
            .semantics { role = Role.Button; contentDescription = title }
            .padding(Spacing.lg),
    ) {
        Image(
            painter = painterResource(illustration),
            contentDescription = null,
            modifier = Modifier.size(Dimens.illustrationObject).align(Alignment.TopEnd),
        )
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = onContainer)
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = onContainer,
                modifier = Modifier.padding(top = Spacing.sm).fillMaxWidth(0.6f),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(Dimens.touchTarget)
                .background(onContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = container,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Preview(name = "Choix maison – clair", showBackground = true)
@Preview(name = "Choix maison – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HouseChoicePreview() {
    CacheCroutTheme { HouseChoiceScreen(onCreate = {}, onJoin = {}) }
}
