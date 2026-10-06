package com.aleksekhhin.lovence.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object LovenceTheme {
    val colors: LovenceColors @Composable @ReadOnlyComposable get() = LocalLovenceColors.current
    val type: LovenceType @Composable @ReadOnlyComposable get() = LocalLovenceType.current
}

@Composable
fun LovenceTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (darkTheme) DarkColors else LightColors
    val scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = c.accent, onPrimary = c.onAccent, background = c.bg, onBackground = c.text,
        surface = c.surface, onSurface = c.text, surfaceVariant = c.surface2, onSurfaceVariant = c.textMuted,
        outline = c.divider, outlineVariant = c.divider, scrim = c.scrim,
    )
    CompositionLocalProvider(LocalLovenceColors provides c, LocalLovenceType provides lovenceType) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
