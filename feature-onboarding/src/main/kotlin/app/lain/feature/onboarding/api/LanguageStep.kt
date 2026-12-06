package app.lain.feature.onboarding.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.lain.feature.onboarding.R
import app.lain.ui.components.HainButton
import app.lain.ui.components.HainButtonStyle
import app.lain.ui.pim.LivePim
import app.lain.ui.pim.PimState
import app.lain.ui.theme.LocalHainColors
import app.lain.ui.theme.LocalHainSpacing
import app.lain.ui.theme.LocalHainTypography

/** Language Lain can speak, as a BCP-47 tag ("de", "en"). */
const val LANGUAGE_DE = "de"
const val LANGUAGE_EN = "en"

/** 2f (T-055): first screen of the onboarding. One tap sets the app and answer language. */
@Composable
fun LanguageStep(
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHainColors.current
    val type = LocalHainTypography.current
    val spacing = LocalHainSpacing.current
    Column(
        modifier
            .fillMaxSize()
            .background(tourBackground())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        LivePim(state = PimState.HAPPY, size = 88.dp)
        Spacer(Modifier.height(spacing.xl))
        BasicText(
            stringResource(R.string.language_title),
            style = type.display.copy(color = colors.text, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(spacing.md))
        BasicText(
            stringResource(R.string.language_body),
            style = type.body.copy(color = colors.textMuted, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(spacing.xl))
        HainButton("English", { onPick(LANGUAGE_EN) }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(spacing.md))
        HainButton("Deutsch", { onPick(LANGUAGE_DE) }, Modifier.fillMaxWidth(), HainButtonStyle.SECONDARY)
    }
}
