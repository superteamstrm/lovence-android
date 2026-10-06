package com.aleksekhhin.lovence.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic tokens from prototype/assets/tokens.css (palette v4). Components take colour only from here. */
@Immutable
data class LovenceColors(
    val bg: Color, val surface: Color, val surface2: Color, val tint: Color, val tint2: Color, val tintStrong: Color,
    val sageSoft: Color, val sageStrong: Color, val beige: Color, val divider: Color,
    val paper: Color, val paperEdge: Color, val paperRule: Color,
    val text: Color, val text2: Color, val textMuted: Color, val textInverse: Color,
    val accentWarm: Color, val accent: Color, val accentStrong: Color, val accentText: Color, val accentDeep: Color,
    val accentSoft: Color, val onAccent: Color, val sage: Color, val sageText: Color,
    val sos: Color, val sosSoft: Color, val onSos: Color, val warn: Color, val warnSoft: Color,
    val disabledBg: Color, val disabledFg: Color, val scrim: Color, val isDark: Boolean,
)

val LightColors = LovenceColors(
    bg = Color(0xFFF8F6F1), surface = Color(0xFFFAF9F5), surface2 = Color(0xFFEFEEEB), tint = Color(0xFFEFE2D6),
    tint2 = Color(0xFFF5EEE3), tintStrong = Color(0xFFE4CFBF), sageSoft = Color(0xFFEAE8DC), sageStrong = Color(0xFFD2D3BC),
    beige = Color(0xFFEEE9DE), divider = Color(0xFFE2DCD1), paper = Color(0xFFFFFDF9), paperEdge = Color(0xFF9A8C7E),
    paperRule = Color(0xFFEAE3D6), text = Color(0xFF3F2E22), text2 = Color(0xFF5A4A3E), textMuted = Color(0xFF6D6056),
    textInverse = Color(0xFFF8F6F1), accentWarm = Color(0xFFA0745C), accent = Color(0xFF86593F), accentStrong = Color(0xFF7E533A),
    accentText = Color(0xFF86593F), accentDeep = Color(0xFF7E533A), accentSoft = Color(0x1FA0745C), onAccent = Color.White,
    sage = Color(0xFFAFAF96), sageText = Color(0xFF5E6B52), sos = Color(0xFF3F2E22), sosSoft = Color(0xFFEFE2D6), onSos = Color.White,
    warn = Color(0xFF7A5A12), warnSoft = Color(0xFFF5EEE3), disabledBg = Color(0xFFEFEEEB), disabledFg = Color(0xFF6D6056),
    scrim = Color(0x593B2A24), isDark = false,
)

/** Dark paper/paperEdge/paperRule are not in tokens.css (sheet reviewed in light only): derived, to confirm in the Figma pass. */
val DarkColors = LightColors.copy(
    bg = Color(0xFF241C18), surface = Color(0xFF2F2621), surface2 = Color(0xFF3A302A), tint = Color(0xFF3E2E27),
    tintStrong = Color(0xFF4B3831), sageStrong = Color(0xFF3A3D31), divider = Color(0x1AFFFFFF), text = Color(0xFFF6EDE2),
    text2 = Color(0xFFE0D3C5), textMuted = Color(0xFFC9B8A9), textInverse = Color(0xFF241C18), accent = Color(0xFFF0A78E),
    accentStrong = Color(0xFFF6B9A3), accentWarm = Color(0xFFE89A80), accentText = Color(0xFFF3B29B), accentDeep = Color(0xFFF8C9B7),
    accentSoft = Color(0x29F0A78E), onAccent = Color(0xFF241C18), sos = Color(0xFFF58C7E), sosSoft = Color(0xFF3F2622),
    onSos = Color(0xFF241C18), sageText = Color(0xFF8FC79B), sageSoft = Color(0xFF253327), warn = Color(0xFFE9C56C),
    warnSoft = Color(0xFF3A3018), disabledBg = Color(0xFF3A302A), disabledFg = Color(0xFFB8A697),
    paper = Color(0xFF2F2621), paperEdge = Color(0xFF8A7C6E), paperRule = Color(0xFF3A302A), scrim = Color(0x8C000000), isDark = true,
)

val LocalLovenceColors = staticCompositionLocalOf { LightColors }
