package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

enum class RowTone { Default, Sos }

/** 40 dp sticker or icon tile + title + subtitle + chevron; the SOS tone has no shadow and ink text. */
@Composable
fun ListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    stickerRes: Int? = null,
    icon: ImageVector? = null,
    tone: RowTone = RowTone.Default,
    chevron: Boolean = true,
) {
    val c = LovenceTheme.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val restBg = if (tone == RowTone.Sos) c.sosSoft else c.surface
    val bg by animateColorAsState(if (pressed) c.surface2 else restBg, AppMotion.fast(), label = "rowBg")
    Row(
        modifier.fillMaxWidth()
            .then(if (tone == RowTone.Default) Modifier.shadow(6.dp, AppShapes.md, ambientColor = c.text.copy(.06f), spotColor = c.text.copy(.06f)) else Modifier)
            .background(bg, AppShapes.md)
            .clip(AppShapes.md)
            .clickableWithHaptics(interactionSource = source, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        if (stickerRes != null) Sticker(stickerRes, 40.dp)
        else if (icon != null) Box(Modifier.size(40.dp).background(if (tone == RowTone.Sos) c.surface else c.tint, AppShapes.sm), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (tone == RowTone.Sos) c.sos else c.accentDeep, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = LovenceTheme.type.headline, color = if (tone == RowTone.Sos) c.sos else c.text)
            if (subtitle != null) Text(subtitle, style = LovenceTheme.type.subhead, color = c.textMuted)
        }
        if (chevron) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(20.dp))
    }
}
