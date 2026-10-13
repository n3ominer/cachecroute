package com.cachecrout.app.features.house.presentation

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcSmallTopBar
import com.cachecrout.app.ui.components.NumericKeypad
import com.cachecrout.app.ui.components.PinRow
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Spacing
import com.cachecrout.app.ui.components.errorShake

/** Écran 09 — rejoindre une maison avec le pavé numérique (pas de clavier système). */
@Composable
fun JoinHouseScreen(
    onBack: () -> Unit,
    onJoined: () -> Unit,
    viewModel: JoinHouseViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.joined.collect { onJoined() }
    }
    JoinHouseContent(
        code = state.code,
        hasError = state.error,
        shakeTrigger = state.shakeTrigger,
        confirmEnabled = state.isComplete,
        onDigit = viewModel::onDigit,
        onBackspace = viewModel::onBackspace,
        onConfirm = viewModel::validate,
        onBack = onBack,
    )
}

@Composable
private fun JoinHouseContent(
    code: String,
    hasError: Boolean,
    shakeTrigger: Int,
    confirmEnabled: Boolean,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        CcSmallTopBar(title = stringResource(R.string.join_screen_title), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Spacing.lg))
            Text(
                stringResource(R.string.join_title),
                style = MaterialTheme.typography.headlineMedium,
                color = cs.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                stringResource(R.string.join_body),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.xl))
            PinRow(code = code, hasError = hasError, modifier = Modifier.errorShake(shakeTrigger))
            // Hauteur réservée pour le message : évite tout saut de mise en page.
            Box(modifier = Modifier.heightIn(min = 24.dp).padding(top = Spacing.sm), contentAlignment = Alignment.Center) {
                if (hasError) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    ) {
                        Icon(painterResource(R.drawable.ic_alert), null, tint = cs.error, modifier = Modifier.size(14.dp))
                        Text(stringResource(R.string.join_invalid), style = MaterialTheme.typography.bodyMedium, color = cs.error)
                    }
                }
            }
        }
        NumericKeypad(
            onDigit = onDigit,
            onBackspace = onBackspace,
            onConfirm = onConfirm,
            confirmEnabled = confirmEnabled,
            modifier = Modifier.padding(bottom = Spacing.xl),
        )
    }
}

@Preview(name = "Rejoindre – clair", showBackground = true)
@Preview(name = "Rejoindre – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun JoinHousePreview() {
    CacheCroutTheme {
        JoinHouseContent("48", false, 0, false, {}, {}, {}, {})
    }
}

@Preview(name = "Rejoindre – erreur", showBackground = true)
@Composable
private fun JoinHouseErrorPreview() {
    CacheCroutTheme {
        JoinHouseContent("4827", true, 1, true, {}, {}, {}, {})
    }
}
