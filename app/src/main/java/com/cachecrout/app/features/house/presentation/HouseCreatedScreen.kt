package com.cachecrout.app.features.house.presentation

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcButtonKind
import com.cachecrout.app.ui.components.CcSnackbarHost
import com.cachecrout.app.ui.components.Illustration
import com.cachecrout.app.ui.components.PinRow
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Spacing
import kotlinx.coroutines.launch

/**
 * Écran 08b — maison créée : illustration, code à 4 tuiles, Copier / Partager, CTA.
 *
 * « Accéder au stock » ENTRE dans la maison (elle n'était pas encore courante) puis remonte
 * l'événement au graphe de navigation.
 */
@Composable
fun HouseCreatedScreen(
    code: String,
    name: String,
    onAccessStock: () -> Unit,
    viewModel: HouseCreatedViewModel = hiltViewModel(),
) {
    HouseCreatedContent(
        code = code,
        name = name,
        onAccessStock = {
            viewModel.enterHouse(code)
            onAccessStock()
        },
    )
}

@Composable
private fun HouseCreatedContent(code: String, name: String, onAccessStock: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.snackbar_code_copied)
    val shareMessage = stringResource(R.string.share_house_code, code)

    Scaffold(snackbarHost = { CcSnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Illustration(R.drawable.ill_success, size = Dimens.illustrationScene)
            Text(
                stringResource(R.string.house_created_title),
                style = MaterialTheme.typography.headlineLarge,
                color = cs.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                HtmlCompat.fromHtml(stringResource(R.string.house_created_body, name), HtmlCompat.FROM_HTML_MODE_LEGACY).toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.lg))

            // Carte du code d'invitation.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.primaryContainer, MaterialTheme.shapes.large)
                    .padding(vertical = Spacing.md, horizontal = Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(R.string.invite_code_label).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onPrimaryContainer,
                )
                Spacer(Modifier.height(Spacing.smPlus))
                PinRow(code = code, hasError = false)
            }
            Spacer(Modifier.height(Spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                CcButton(
                    text = stringResource(R.string.action_copy),
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
                    },
                    modifier = Modifier.weight(1f),
                    kind = CcButtonKind.Outlined,
                    icon = R.drawable.ic_copy,
                )
                CcButton(
                    text = stringResource(R.string.action_share),
                    onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                        context.startActivity(Intent.createChooser(share, null))
                    },
                    modifier = Modifier.weight(1f),
                    kind = CcButtonKind.Tonal,
                    icon = R.drawable.ic_share,
                )
            }
            Spacer(Modifier.height(Spacing.lg))
            CcButton(
                text = stringResource(R.string.action_go_stock),
                onClick = onAccessStock,
                modifier = Modifier.fillMaxWidth(),
                height = Dimens.buttonHeightHero,
            )
            Spacer(Modifier.height(Spacing.lg))
        }
    }
}

@Preview(name = "Maison créée – clair", showBackground = true)
@Preview(name = "Maison créée – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HouseCreatedPreview() {
    CacheCroutTheme { HouseCreatedContent(code = "4827", name = "Coloc des Lilas", onAccessStock = {}) }
}
