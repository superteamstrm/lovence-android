package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

enum class ButtonVariant { Primary, Secondary, Tertiary, Sos, Quiet }

/** Waiting = nothing to act on yet: quiet outline, the label says what it needs, still announced. */
enum class ButtonState { Default, Waiting, Loading, Disabled }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    state: ButtonState = ButtonState.Default,
    icon: ImageVector? = null,
    fullWidth: Boolean = true,
    height: Dp? = null,
) {
    val c = LovenceTheme.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val active = state == ButtonState.Default
    val tertiary = variant == ButtonVariant.Tertiary
    val shape = AppShapes.lg
    val targetBg = when {
        state == ButtonState.Disabled || state == ButtonState.Loading -> c.disabledBg
        state == ButtonState.Waiting -> Color.Transparent
        variant == ButtonVariant.Primary -> if (pressed) c.accentStrong else c.accent
        variant == ButtonVariant.Secondary -> c.tint
        variant == ButtonVariant.Sos -> c.sos
        variant == ButtonVariant.Quiet -> c.surface
        else -> Color.Transparent
    }
    val targetFg = when {
        state == ButtonState.Disabled || state == ButtonState.Loading -> c.disabledFg
        state == ButtonState.Waiting -> c.textMuted
        variant == ButtonVariant.Primary -> c.onAccent
        variant == ButtonVariant.Secondary -> c.accentDeep
        variant == ButtonVariant.Sos -> c.onSos
        variant == ButtonVariant.Quiet -> c.text
        else -> c.accentText
    }
    val bg by animateColorAsState(targetBg, AppMotion.standard(), label = "btnBg")
    val fg by animateColorAsState(targetFg, AppMotion.standard(), label = "btnFg")
    val scale by animateFloatAsState(if (pressed && active) 0.98f else 1f, AppMotion.fast(), label = "btnScale")
    val h = height ?: if (tertiary) 44.dp else AppSpacing.cta
    val elevation = if (active && (variant == ButtonVariant.Primary || variant == ButtonVariant.Sos)) 8.dp else 0.dp
    val borderMod = when {
        state == ButtonState.Waiting && !tertiary -> Modifier.border(1.dp, c.paperEdge, shape)
        variant == ButtonVariant.Quiet && active -> Modifier.border(1.dp, c.divider, shape)
        else -> Modifier
    }
    val weight = if (tertiary || state == ButtonState.Waiting) FontWeight.Medium else FontWeight.SemiBold
    Row(
        modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = AppSpacing.hit)
            .height(h)
            .scale(scale)
            .shadow(elevation, shape, ambientColor = c.accent.copy(alpha = .22f), spotColor = c.accent.copy(alpha = .22f))
            .background(bg, shape)
            .then(borderMod)
            .clip(shape)
            .clickableWithHaptics(enabled = active, interactionSource = source, onClick = onClick)
            .semantics { if (!active) disabled() }
            .padding(horizontal = if (tertiary) 12.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state == ButtonState.Loading) CircularProgressIndicator(Modifier.size(18.dp), color = fg, strokeWidth = 2.dp)
        else if (icon != null) Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Text(text, style = LovenceTheme.type.body.copy(fontWeight = weight), color = fg, maxLines = 2)
    }
}
