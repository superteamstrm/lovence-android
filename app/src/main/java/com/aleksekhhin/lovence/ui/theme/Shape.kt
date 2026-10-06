package com.aleksekhhin.lovence.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Radii stay in fixed dp (tokens.css: 14 / 18 / 22 / 28, pill). */
object AppShapes {
    val sm = RoundedCornerShape(14.dp)
    val md = RoundedCornerShape(18.dp)
    val lg = RoundedCornerShape(22.dp)
    val xl = RoundedCornerShape(28.dp)
    val paper = RoundedCornerShape(12.dp)
    val pill = RoundedCornerShape(999.dp)
    val sheetTop = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}
