package com.aleksekhhin.lovence.modules.sos.simulator

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.navigation.SosRoute
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppCard
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.CardKind
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.androidx.compose.koinViewModel

/** 25 SOS · How it would go — an honest simulation, framed as one; nothing is sent. */
@Composable
fun SimulatorScreen(flow: SosFlowViewModel, vm: SimulatorViewModel = koinViewModel()) {
    val flowState by flow.state.collectAsStateWithLifecycle()
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        vm.play(flowState.draft, instant = Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f)
    }
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val enter = fadeIn(AppMotion.standard()) + slideInVertically(AppMotion.standard()) { it / 3 }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.sos_sim_title), NavLeading.Back, flow::back)
            Text(stringResource(R.string.sos_sim_lede), style = t.body, color = c.textMuted, modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs))
            val frameA11y = stringResource(R.string.sos_sim_frame_a11y)
            Column(
                Modifier.padding(AppSpacing.md).fillMaxWidth().background(c.surface, AppShapes.xl).border(1.dp, c.divider, AppShapes.xl).padding(12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite; contentDescription = frameA11y },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.sos_sim_frame_label), style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally).background(c.surface2, AppShapes.pill).padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Bubble(s.myMessage, me = true, meta = s.myMeta)
                s.replies.forEach { r -> AnimatedVisibility(true, enter = enter) { Bubble(r.text, me = false, meta = r.meta) } }
                AnimatedVisibility(s.typing, enter = enter, exit = fadeOut(AppMotion.fast())) { TypingDots() }
            }
            AnimatedVisibility(s.question, enter = enter) {
                AppCard(Modifier.padding(horizontal = AppSpacing.md), CardKind.Tint) {
                    Text(stringResource(R.string.sos_sim_q_title), style = t.headline, color = c.accentDeep)
                    Text(stringResource(R.string.sos_sim_q_body), style = t.callout, color = c.text2, modifier = Modifier.padding(top = 4.dp))
                }
            }
            DockSpacer(2)
        }
        BottomDock {
            AppButton(stringResource(R.string.sos_sim_keep_unsent), { flow.go(SosRoute.Vault) })
            AppButton(stringResource(R.string.sos_sim_talk), flow::openHuman, variant = ButtonVariant.Tertiary)
        }
    }
}

@Composable
private fun Bubble(text: String, me: Boolean, meta: String?) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (me) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text,
            modifier = Modifier.widthIn(max = 220.sdp).background(if (me) c.tint else c.surface2, AppShapes.md).padding(horizontal = 14.dp, vertical = 10.dp),
        )
        // Keyed on the value: a leaving meta keeps its own text while it fades.
        AnimatedContent(meta, transitionSpec = { fadeIn(AppMotion.standard()) togetherWith fadeOut(AppMotion.standard()) using null }, label = "meta") { m ->
            if (m != null) Text(m, style = t.caption, color = c.textMuted)
        }
    }
}

@Composable
private fun TypingDots() {
    val c = LovenceTheme.colors
    val tr = rememberInfiniteTransition(label = "typing")
    Row(Modifier.background(c.surface2, AppShapes.md).padding(horizontal = 14.dp, vertical = 13.dp).clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            val a by tr.animateFloat(0.35f, 1f, infiniteRepeatable(tween(1000, delayMillis = i * 150, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "dot$i")
            Box(Modifier.size(7.dp).graphicsLayer { alpha = a; translationY = -2f * (a - 0.35f) / 0.65f }.background(c.textMuted, CircleShape))
        }
    }
}
