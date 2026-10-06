package com.aleksekhhin.lovence.modules.sos.views

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.Sticker
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import kotlinx.coroutines.delay

/**
 * docs/motion-sos-kept.md: the letter card (her own words) waits 400 ms, drops 112 px into the jar over 700 ms on
 * the breath curve (scale 1 → 0.18, −3° → −8°, fades over the last 25 %), then the jar settles 1 → 1.035 → 1.
 * Reduce Motion shows the end state. Decorative; the title carries the meaning.
 */
@Composable
fun KeptHero(excerpt: String, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val view = LocalView.current
    val reduce = remember { Settings.Global.getFloat(view.context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val drop = remember { Animatable(if (reduce) 1f else 0f) }
    val jar = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        if (reduce) return@LaunchedEffect
        delay(400)
        drop.animateTo(1f, tween(700, easing = AppMotion.breath))
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        jar.animateTo(1.035f, tween(160, easing = AppMotion.outQuart))
        jar.animateTo(1f, tween(160, easing = AppMotion.outQuart))
    }
    val dropPx = with(LocalDensity.current) { 85.sdp.toPx() }   // 112 px
    Box(modifier.size(153.sdp, 150.sdp).clearAndSetSemantics {}, contentAlignment = Alignment.TopCenter) {   // 200×196 px
        Sticker(
            R.drawable.sticker_sos_unsent_jar, 114.sdp,
            Modifier.align(Alignment.TopStart).offset(19.sdp, 35.sdp)
                .graphicsLayer { scaleX = jar.value; scaleY = jar.value; transformOrigin = TransformOrigin(0.5f, 0.85f) },
        )
        if (drop.value < 1f) Box(
            Modifier.width(128.sdp).graphicsLayer {
                val p = drop.value
                translationY = dropPx * p
                rotationZ = -3f - 5f * p
                scaleX = 1f - 0.82f * p
                scaleY = scaleX
                alpha = if (p < 0.75f) 1f else 1f - (p - 0.75f) / 0.25f
            }.background(c.surface, AppShapes.paper).border(1.dp, c.divider, AppShapes.paper).padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Text(excerpt, style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}
