package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** Pinned CTA area above the navigation bar; content scrolls under it (reserve with DockSpacer). */
@Composable
fun BoxScope.BottomDock(content: @Composable ColumnScope.() -> Unit) {
    val c = LovenceTheme.colors
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(Brush.verticalGradient(0f to c.bg.copy(alpha = 0f), 0.3f to c.bg, 1f to c.bg))
            .padding(top = 24.dp).padding(horizontal = AppSpacing.md).navigationBarsPadding().padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

/** Reserve space under scrolling content for a 1- or 2-button dock. */
@Composable
fun DockSpacer(buttons: Int = 1) = Spacer(Modifier.height(if (buttons == 1) 122.dp else 170.dp).navigationBarsPadding())
