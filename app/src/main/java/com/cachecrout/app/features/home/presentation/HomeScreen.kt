package com.cachecrout.app.features.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cachecrout.app.R
import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcButtonKind
import com.cachecrout.app.ui.components.CcConfirmDialog
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Spacing

/**
 * Accueil (placeholder) : « Bonjour {pseudo} », nom et code de la maison, et déconnexion
 * (avec dialogue de confirmation). Les onglets Stock/Courses/Chat/Réglages sont hors périmètre.
 */
@Composable
fun HomeScreen(
    onSignedOut: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val house by viewModel.house.collectAsStateWithLifecycle()
    HomeContent(
        displayName = viewModel.displayName,
        house = house,
        onLogout = {
            viewModel.signOut()
            onSignedOut()
        },
    )
}

@Composable
private fun HomeContent(displayName: String?, house: House?, onLogout: () -> Unit) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.home_greeting, displayName ?: ""),
                style = MaterialTheme.typography.headlineLarge,
                color = cs.onBackground,
                textAlign = TextAlign.Center,
            )
            if (house != null) {
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = house.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                )
                Text(
                    text = "${stringResource(R.string.invite_code_label)} · ${house.code}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = stringResource(R.string.home_placeholder_body),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.xl))
            CcButton(
                text = stringResource(R.string.action_logout),
                onClick = { showLogoutDialog = true },
                kind = CcButtonKind.OutlinedError,
                icon = R.drawable.ic_logout,
            )
        }
    }

    if (showLogoutDialog) {
        CcConfirmDialog(
            title = stringResource(R.string.logout_title),
            message = stringResource(R.string.logout_message),
            confirmLabel = stringResource(R.string.action_logout),
            dismissLabel = stringResource(R.string.action_cancel),
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false },
            icon = R.drawable.ic_logout,
        )
    }
}

@Preview(name = "Accueil – clair", showBackground = true)
@Preview(name = "Accueil – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    CacheCroutTheme {
        HomeContent(
            displayName = "Thomas",
            house = House(id = "lilas", name = "Coloc des Lilas", code = "4827", memberCount = 4),
            onLogout = {},
        )
    }
}
