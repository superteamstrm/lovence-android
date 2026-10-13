package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

enum class Tab(val labelRes: Int, val onRes: Int, val offRes: Int, val a11yRes: Int) {
    Home(R.string.tab_home, R.drawable.ic_tab_home_on, R.drawable.ic_tab_home_off, R.string.tab_home),
    Explore(R.string.tab_explore, R.drawable.ic_tab_explore_on, R.drawable.ic_tab_explore_off, R.string.tab_explore),
    Sos(R.string.tab_sos, R.drawable.ic_tab_sos_on, R.drawable.ic_tab_sos_off, R.string.tab_sos_a11y),
    Profile(R.string.tab_profile, R.drawable.ic_tab_profile_on, R.drawable.ic_tab_profile_off, R.string.tab_profile),
}

/** The designer's tab bar: paper surface, hairline, 22 dp drawn icons, caption label, 28×2 underline on the selected tab. */
@Composable
fun TabBar(selected: Tab?, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    Column(modifier.fillMaxWidth().background(c.surface)) {
        Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(60.dp)) { // inset outside the 60 dp bar, not inside it
            Tab.entries.forEach { tab ->
                val on = tab == selected
                val tint by animateColorAsState(if (on) c.accentText else c.textMuted, AppMotion.standard(), label = "tab")
                val label = stringResource(tab.labelRes)
                val a11y = stringResource(tab.a11yRes)
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .clickableWithHaptics(role = Role.Tab, useDefaultIndication = false) { onSelect(tab) }
                        .semantics { contentDescription = a11y; this.selected = on },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // No tint: the drawings are two-tone (sage fill over a darker outline when off, tan over
                    // brown when on) and a tint flattened them to one colour. iOS ships the same SVGs with
                    // `template-rendering-intent: original` and no dark variant, so they stay as drawn in both
                    // themes. The label and the underline below still follow the theme.
                    Image(painterResource(if (on) tab.onRes else tab.offRes), null, Modifier.size(22.dp))
                    Text(label, style = LovenceTheme.type.caption.copy(fontWeight = FontWeight.SemiBold), color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                    Box(Modifier.padding(top = 2.dp).size(28.dp, 2.dp).background(if (on) tint else Color.Transparent, AppShapes.pill))
                }
            }
        }
    }
}
