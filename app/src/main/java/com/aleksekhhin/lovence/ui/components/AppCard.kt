package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

enum class CardKind { Plain, Tint, Sos }

@Composable
fun AppCard(modifier: Modifier = Modifier, kind: CardKind = CardKind.Plain, content: @Composable ColumnScope.() -> Unit) {
    val c = LovenceTheme.colors
    val bg = when (kind) { CardKind.Plain -> c.surface; CardKind.Tint -> c.tint; CardKind.Sos -> c.sosSoft }
    Column(
        modifier
            .then(if (kind == CardKind.Plain) Modifier.shadow(6.dp, AppShapes.lg, ambientColor = c.text.copy(.06f), spotColor = c.text.copy(.06f)) else Modifier)
            .background(bg, AppShapes.lg)
            .padding(AppSpacing.md),
        content = content,
    )
}
