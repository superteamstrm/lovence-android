package com.aleksekhhin.lovence.modules.sos.views

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.aleksekhhin.lovence.domain.sos.BreathState
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SMALL = 0.72f

/**
 * docs/motion-breathing.md: outer 240 / inner 188 / core 136 (px); rings scale 0.72↔1.0 on the breath curve,
 * the inner ring 80 ms behind; the core never scales. Pause freezes the rings where they are; Resume continues
 * for the remaining seconds of the phase. Reduce Motion (animator scale 0) keeps the rings at 1.0.
 */
@Composable
fun BreathRings(state: BreathState, phaseLabel: String, modifier: Modifier = Modifier, secondsText: String? = null) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val view = LocalView.current
    val reduceMotion = remember { Settings.Global.getFloat(view.context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val target = if (reduceMotion || state.phase.isBig) 1f else SMALL
    val outer = remember { Animatable(if (reduceMotion) 1f else SMALL) }   // the timer starts with the rings small
    val inner = remember { Animatable(outer.value) }

    LaunchedEffect(state.phase, state.running, reduceMotion) {
        if (!state.running) { outer.stop(); inner.stop(); return@LaunchedEffect }
        val remaining = state.secondsLeft * 1000
        launch { outer.animateTo(target, tween(remaining, easing = AppMotion.breath)) }
        launch { delay(80); inner.animateTo(target, tween(remaining, easing = AppMotion.breath)) }
    }
    // One soft tick at the start of each phase, never on the countdown and never while paused.
    LaunchedEffect(state.phase) { if (state.running) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }

    Box(modifier.size(183.sdp), contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().graphicsLayer { scaleX = outer.value; scaleY = outer.value }.background(c.tint, CircleShape))
        Box(Modifier.size(143.sdp).graphicsLayer { scaleX = inner.value; scaleY = inner.value }.background(c.tintStrong, CircleShape))
        Column(
            Modifier.size(104.sdp).background(c.surface, CircleShape).border(AppSpacing.hairline, c.divider, CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(phaseLabel, style = t.displayM, color = c.accentDeep, textAlign = TextAlign.Center, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Text(secondsText ?: state.secondsLeft.toString(), style = (if (secondsText != null) t.footnote else t.title2.copy(fontWeight = FontWeight.Medium)), color = if (secondsText != null) c.textMuted else c.text2, textAlign = TextAlign.Center, modifier = Modifier.clearAndSetSemantics {})
        }
    }
}
