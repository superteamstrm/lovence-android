package com.aleksekhhin.lovence.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 8 pt grid from tokens.css, scaled; ergonomics (hit floor, hairlines) stay fixed. */
object AppSpacing {
    val xxs: Dp @Composable get() = 3.sdp     // 4 px
    val xs: Dp @Composable get() = 6.sdp      // 8 px
    val sm: Dp @Composable get() = 9.sdp      // 12 px
    val md: Dp @Composable get() = 12.sdp     // 16 px (gutter)
    val lg: Dp @Composable get() = 15.sdp     // 20 px
    val xl: Dp @Composable get() = 18.sdp     // 24 px
    val xxl: Dp @Composable get() = 24.sdp    // 32 px
    val section: Dp @Composable get() = 21.sdp // 28 px
    val cta: Dp @Composable get() = 43.sdp    // 56 px primary CTA
    val hairline = 0.5.dp
    val stroke = 1.5.dp
    val hit = 48.dp
}
