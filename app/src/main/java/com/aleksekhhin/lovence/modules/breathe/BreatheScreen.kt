package com.aleksekhhin.lovence.modules.breathe

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.sos.BreathPhase
import com.aleksekhhin.lovence.domain.sos.BreathingSession
import com.aleksekhhin.lovence.modules.sos.views.BreathRings
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

/** 10 Breathe — sixty seconds, one button; Skip and a static (no-motion) version. Reuses the SOS rings. */
@Composable
fun BreatheScreen(nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val session = remember { BreathingSession(scope) }
    val s by session.state.collectAsStateWithLifecycle()
    var elapsed by remember { mutableIntStateOf(0) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var static by remember { mutableStateOf(false) }
    val total = 60
    LaunchedEffect(Unit) { session.state.collectLatest { st -> if (st.running) { while (true) { delay(1000); elapsed++; if (elapsed >= total) { session.stop(); finished = true; break } } } } }
    val label = when { finished -> stringResource(R.string.breathe_well_done); !started -> stringResource(R.string.breathe_ready)
        else -> stringResource(when (s.phase) { BreathPhase.In -> R.string.breath_in; BreathPhase.Out -> R.string.breath_out; else -> R.string.breath_hold }) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            NavBar(stringResource(R.string.breathe_title), NavLeading.Close, nav::goBack)
            PageHeader(stringResource(R.string.breathe_h1), stringResource(R.string.sos_pause_lede), Modifier.padding(horizontal = AppSpacing.md + 12.dp), center = true)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                BreathRings(if (static) s.copy(phase = BreathPhase.HoldFull, running = false) else s, label, secondsText = if (finished) stringResource(R.string.breathe_how_now) else if (!started) "4 · 4 · 4 · 4" else null)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Track(elapsed / total.toFloat(), Modifier.width(122.sdp))
                Text(stringResource(R.string.breathe_left, (total - elapsed).coerceAtLeast(0)), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, textAlign = TextAlign.Center)
            }
            DockSpacer(2)
        }
        BottomDock {
            AppButton(stringResource(when { finished -> R.string.breathe_again; !started -> R.string.breathe_start; s.running -> R.string.sos_pause_pause; else -> R.string.sos_pause_resume }), onClick = {
                when { finished -> { elapsed = 0; finished = false; session.start() }; !started -> { started = true; session.start() }; s.running -> session.pause(); else -> session.resume() }
            })
            Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TextLink(stringResource(R.string.breathe_skip), { session.stop(); elapsed = total; finished = true }, small = true)
                TextLink(stringResource(if (static) R.string.breathe_animated_version else R.string.breathe_static_version), { static = !static }, small = true)
            }
        }
    }
}
