package com.aleksekhhin.lovence.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Design canvas is 393 px wide; a prototype px becomes px * 300/393 and is written as N.sdp. */
const val SDP_FACTOR = 300f / 393f
private const val BASE_WIDTH_DP = 300f

/** 1.sdp == 1.dp on a 300 dp wide screen and scales linearly with width (same model as sdp-compose). */
val Int.sdp: Dp @Composable get() = (this * LocalConfiguration.current.screenWidthDp / BASE_WIDTH_DP).dp

/** Font size that scales with width AND follows the user's font scale (sp). */
val Int.ssp: TextUnit @Composable get() = (this * LocalConfiguration.current.screenWidthDp / BASE_WIDTH_DP).sp

/** Function forms for call sites where the property syntax reads badly. */
@Composable fun ssp(v: Int): TextUnit = v.ssp
@Composable fun sdp(v: Int): Dp = v.sdp
