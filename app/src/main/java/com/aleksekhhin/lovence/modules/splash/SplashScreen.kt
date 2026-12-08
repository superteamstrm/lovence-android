package com.aleksekhhin.lovence.modules.splash

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import kotlinx.coroutines.delay
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * 00a Splash: the promise, one proof line and the loader (prototype `Welcome.html` §32, Figma
 * 1795:7309). Not the system splash — that one can only centre an icon on a colour, and this
 * screen has a wordmark, a proof line and a bar.
 *
 * The icon starts where the system splash leaves it, centred and large, and travels to its place
 * in the layout while the words fade in. Without that the handoff is a visible jump: the system
 * draws the icon in the middle of the window at roughly twice this size.
 */
@Composable
fun SplashScreen(vm: SplashViewModel = koinViewModel(), nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val progress by vm.progress.collectAsStateWithLifecycle()
    val next by vm.next.collectAsStateWithLifecycle()

    var landed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { landed = true; vm.start() }
    // Keeps asking until the splash is gone. One ask would be enough in the normal case, and the
    // repeat is insurance against the failure actually seen: the bar reached the end and the
    // screen stayed, i.e. the command was sent and never acted on. A dead first screen is the
    // worst thing this app can do, so it is worth three lines. The loop dies with the composable
    // the moment navigation lands, and `replace` is pop-to-root + single-top, so asking twice is
    // the same as asking once.
    LaunchedEffect(next) {
        val route = next ?: return@LaunchedEffect
        while (true) { nav.replace(route); delay(RETRY_MS) }
    }
    val iconSize by animateDpAsState(if (landed) 67.sdp else 134.sdp, tween(HANDOFF_MS), label = "splashIcon")
    val words by animateFloatAsState(if (landed) 1f else 0f, tween(HANDOFF_MS, delayMillis = HANDOFF_MS / 2), label = "splashWords")

    Column(
        Modifier.fillMaxSize().background(c.bg).padding(horizontal = 24.sdp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.app_icon), null, Modifier.size(iconSize).clip(AppShapes.lg))
        Column(
            Modifier.alpha(words),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.sdp),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = t.displayXL.copy(letterSpacing = (-0.01).em),
                color = c.text,
                modifier = Modifier.padding(top = 9.sdp),
            )
            Text(stringResource(R.string.splash_tagline), style = t.callout, color = c.text2, textAlign = TextAlign.Center)
            // 22, not the prototype's 40-minus-gap: the prototype and the Figma frame disagree on
            // these two gaps, and Figma — the later artefact, and the one being signed off — is tighter.
            Column(
                Modifier.padding(top = 22.sdp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.sdp),
            ) {
                Text(proofCount(c.accentText), style = t.displayL.copy(fontSize = 21.ssp, lineHeight = 26.ssp), color = c.text)
                Text(stringResource(R.string.splash_proof_line), style = t.subhead, color = c.textMuted, textAlign = TextAlign.Center)
            }
            Track(progress, Modifier.width(92.sdp))
        }
    }
}

/** The design tints only the plus. The count itself is translatable: digit grouping is not the same everywhere. */
@Composable
private fun proofCount(accent: androidx.compose.ui.graphics.Color): AnnotatedString {
    val raw = stringResource(R.string.splash_proof_count)
    val plus = raw.indexOf('+')
    return buildAnnotatedString {
        if (plus < 0) { append(raw); return@buildAnnotatedString }
        append(raw.substring(0, plus))
        withStyle(SpanStyle(color = accent)) { append(raw.substring(plus)) }
    }
}

private const val HANDOFF_MS = 320
private const val RETRY_MS = 1_500L
