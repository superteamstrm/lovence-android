package com.aleksekhhin.lovence.modules.sos.pause

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.sos.BreathPhase
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.modules.sos.views.BreathRings
import com.aleksekhhin.lovence.navigation.SosRoute
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.androidx.compose.koinViewModel

/** 21 SOS · Pause — grounding first. */
@Composable
fun PauseScreen(flow: SosFlowViewModel, vm: PauseViewModel = koinViewModel()) {
    val s by vm.session.state.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    BackHandler { flow.requestLeave() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.onBackground() }
    val label = stringResource(when (s.phase) { BreathPhase.In -> R.string.breath_in; BreathPhase.Out -> R.string.breath_out; else -> R.string.breath_hold })
    val toggleA11y = stringResource(if (s.running) R.string.sos_pause_pause_a11y else R.string.sos_pause_resume_a11y)

    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            NavBar(stringResource(R.string.sos_pause_title), NavLeading.Close, flow::requestLeave)
            Column(
                Modifier.padding(horizontal = AppSpacing.xl).padding(top = AppSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(stringResource(R.string.sos_pause_h1), style = t.displayL, color = c.text, textAlign = TextAlign.Center)
                Text(stringResource(R.string.sos_pause_lede), style = t.body, color = c.textMuted, textAlign = TextAlign.Center)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { BreathRings(s, label) }
            Box(Modifier.heightIn(min = 44.dp).padding(horizontal = AppSpacing.xl), contentAlignment = Alignment.Center) {
                androidx.compose.animation.AnimatedVisibility(visible = s.rounds >= 1, enter = fadeIn(tween(AppMotion.STANDARD))) {
                    Text(stringResource(R.string.sos_pause_round_note), style = t.callout, color = c.text2, textAlign = TextAlign.Center)
                }
            }
            Row(Modifier.padding(top = AppSpacing.xs), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                AppButton(
                    stringResource(if (s.running) R.string.sos_pause_pause else R.string.sos_pause_resume), vm::toggle,
                    Modifier.widthIn(min = 101.sdp).semantics { contentDescription = toggleA11y },
                    ButtonVariant.Quiet, icon = if (s.running) Icons.Default.Pause else Icons.Default.PlayArrow, fullWidth = false, height = 44.dp,
                )
                AppButton(stringResource(R.string.sos_pause_skip), { flow.go(SosRoute.Options) }, variant = ButtonVariant.Tertiary, fullWidth = false)
            }
            DockSpacer(buttons = 2)
        }
        BottomDock {
            AppButton(stringResource(R.string.sos_pause_calmer), { flow.go(SosRoute.Options) })
            AppButton(stringResource(R.string.sos_talk_human_instead), flow::openHuman, variant = ButtonVariant.Tertiary, icon = Icons.Default.Phone)
        }
    }
}
