package com.cachecrout.app.features.onboarding.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcButtonKind
import com.cachecrout.app.ui.components.Illustration
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Une page d'onboarding : illustration + titre + corps. */
private data class OnboardingPage(
    @DrawableRes val illustration: Int,
    @StringRes val title: Int,
    @StringRes val body: Int,
)

private val pages = listOf(
    OnboardingPage(R.drawable.ill_onboarding_stock, R.string.onb1_title, R.string.onb1_body),
    OnboardingPage(R.drawable.ill_onboarding_courses, R.string.onb2_title, R.string.onb2_body),
    OnboardingPage(R.drawable.ill_onboarding_house, R.string.onb3_title, R.string.onb3_body),
)

/**
 * Onboarding : 3 pages balayables (`HorizontalPager`). « Passer » et « Commencer » terminent ;
 * « Suivant » avance d'une page. Le balayage et les boutons font la même chose (accessibilité).
 *
 * PÉDAGO : `rememberPagerState` conserve la page courante à la recomposition. On ne stocke pas
 * d'état métier ici : l'écran prévient le parent via `onFinished` (state hoisting).
 */
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = Spacing.lg),
    ) {
        // Zone haute : « Passer » aligné à droite.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            CcButton(
                text = stringResource(R.string.action_skip),
                onClick = onFinished,
                kind = CcButtonKind.Text,
                height = Dimens.touchTarget,
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            OnboardingPageContent(pages[page])
        }

        PageIndicator(
            pageCount = pages.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.lg),
        )

        CcButton(
            text = stringResource(if (isLastPage) R.string.action_start else R.string.action_next),
            onClick = {
                if (isLastPage) onFinished() else scope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            height = Dimens.buttonHeightHero,
        )
        Spacer(Modifier.height(Spacing.xl))
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Illustration(page.illustration, size = Dimens.illustrationOnboarding)
        Spacer(Modifier.height(Spacing.xl))
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.smPlus))
        Text(
            text = stringResource(page.body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Indicateur de pages : point actif en capsule 24 × 8, inactifs 8 × 8 (outline estompé). */
@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val label = stringResource(R.string.a11y_onb_page, currentPage + 1, pageCount)
    Row(
        modifier = modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            Box(
                modifier = Modifier
                    .animateContentSize()
                    .height(8.dp)
                    .width(if (active) 24.dp else 8.dp)
                    .background(
                        color = if (active) cs.primary else cs.outline.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Preview(name = "Onboarding – clair", showBackground = true)
@Preview(name = "Onboarding – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OnboardingPreview() {
    CacheCroutTheme { OnboardingScreen(onFinished = {}) }
}
