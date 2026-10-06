package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp

/** The two sage numbers on Kept ("3 urges held this week · 12 days of no contact"). */
@Composable
fun StatPair(left: Pair<String, String>, right: Pair<String, String>, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    Row(
        modifier.fillMaxWidth().background(c.sageSoft, AppShapes.lg).padding(vertical = AppSpacing.md, horizontal = AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(left, right).forEachIndexed { i, (n, l) ->
            if (i == 1) Box(Modifier.width(1.dp).height(44.sdp).background(c.sageText.copy(alpha = .22f)))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(n, style = LovenceTheme.type.displayL.copy(fontSize = 24.ssp, lineHeight = 27.ssp), color = c.sageText)
                Text(l, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = c.sageText, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
