package com.aleksekhhin.lovence.modules.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun WelcomeScreen(viewModel: WelcomeViewModel = koinViewModel()) =
    WelcomeContent(viewModel::onStart, viewModel::onHaveAccount, viewModel.webSubscription.collectAsStateWithLifecycle().value)

/** Figma 00b: the 393×704 art shifted up 119 px and clipped to the top 586; header at y≈457. */
@Composable
private fun WelcomeContent(onStart: () -> Unit, onHaveAccount: () -> Unit, webSubscription: Boolean) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Box(Modifier.fillMaxWidth().height(447.sdp).clipToBounds()) {
            Image(painterResource(R.drawable.welcome_hero), null, Modifier.fillMaxWidth().offset(y = (-60).sdp + (-31).sdp), contentScale = ContentScale.FillWidth)
        }
        // Long translations scroll under the dock instead of colliding with it (en-XA check).
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 349.sdp).padding(horizontal = AppSpacing.md + 6.sdp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text(stringResource(R.string.welcome_title), style = t.display30, color = c.text, textAlign = TextAlign.Center)
            Text(stringResource(R.string.welcome_lede), style = t.callout, color = c.text2, textAlign = TextAlign.Center)
            Spacer(Modifier.height(2.sdp))
            Text(stringResource(R.string.welcome_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center)
            DockSpacer(2)
        }
        BottomDock {
            AppButton(stringResource(R.string.welcome_start), onStart)
            // Sign-in only claims a plan bought on the website. While there are no web plans the
            // row would promise something that does not exist, so the config hides it entirely.
            if (webSubscription) AppButton(stringResource(R.string.welcome_have_account), onHaveAccount, variant = ButtonVariant.Quiet)
        }
    }
}
