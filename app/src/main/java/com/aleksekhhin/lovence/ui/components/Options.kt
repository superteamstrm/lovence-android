package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** `.opt`: quiz/checklist option — selection grammar is blush fill + clay outline + check; circle = one, square = many. */
@Composable
fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, hint: String? = null, multi: Boolean = false) {
    val c = LovenceTheme.colors
    val bg by animateColorAsState(if (selected) c.tint else c.surface, AppMotion.fast(), label = "optBg")
    val border by animateColorAsState(if (selected) c.accent else c.paperEdge, AppMotion.fast(), label = "optBorder")
    val markShape = if (multi) RoundedCornerShape(7.dp) else CircleShape
    Row(
        modifier.fillMaxWidth().background(bg, AppShapes.md).border(1.dp, border, AppShapes.md).clip(AppShapes.md)
            .clickableWithHaptics(role = if (multi) Role.Checkbox else Role.RadioButton, onClick = onClick).semantics { this.selected = selected }
            .heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = LovenceTheme.type.callout.copy(fontWeight = FontWeight.Medium), color = c.text)
            if (hint != null) Text(hint, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 2.dp))
        }
        Box(Modifier.size(24.dp).background(if (selected) c.accent else Color.Transparent, markShape).border(2.dp, if (selected) c.accent else c.paperEdge, markShape), contentAlignment = Alignment.Center) {
            if (selected) Icon(Icons.Default.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp))
        }
    }
}

/** `.step` rows (course / program how-to): numbered circle · title (+ sub) · duration. */
enum class StepState { Done, Now, Next, Locked }

@Composable
fun StepRow(n: Int, title: String, state: StepState, onClick: (() -> Unit)? = null, subtitle: String? = null, duration: String? = null, first: Boolean = false) {
    val c = LovenceTheme.colors
    Column {
        if (!first) Box(Modifier.fillMaxWidth().height(0.5.dp).background(c.divider))
        Row(
            Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickableWithHaptics(useDefaultIndication = false, onClick = onClick) else Modifier).heightIn(min = 44.dp).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(28.dp).background(when (state) { StepState.Done -> c.accentWarm; StepState.Now -> c.accent; else -> c.surface2 }, CircleShape), contentAlignment = Alignment.Center) {
                if (state == StepState.Done) Icon(Icons.Default.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp))
                else Text(n.toString(), style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (state == StepState.Now) c.onAccent else c.text2)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = LovenceTheme.type.subhead, color = if (state == StepState.Locked) c.textMuted else c.text)
                if (subtitle != null) Text(subtitle, style = LovenceTheme.type.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
            }
            if (duration != null) Text(duration, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
        }
    }
}

/** `.prog-hdr` counter line + track (program/course headers). */
@Composable
fun ProgressHeader(left: String, right: String, progress: Float, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(left, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
            Text(right, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
        }
        Track(progress)
    }
}

/** Upper-case 13/18 caption used as a small section label (`.cap` + uppercase). */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, accent: Boolean = false) =
    Text(text.uppercase(), style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold, letterSpacing = androidx.compose.ui.unit.TextUnit(0.3f, androidx.compose.ui.unit.TextUnitType.Sp)), color = if (accent) LovenceTheme.colors.accentText else LovenceTheme.colors.textMuted, modifier = modifier)

/** Page header used by inner screens: serif title 28/34 (`.h-page`) + lede 16/22. */
@Composable
fun PageHeader(title: String, lede: String? = null, modifier: Modifier = Modifier, center: Boolean = false) {
    val c = LovenceTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start) {
        Text(title, style = LovenceTheme.type.displayL.copy(fontSize = com.aleksekhhin.lovence.ui.theme.ssp(21), lineHeight = com.aleksekhhin.lovence.ui.theme.ssp(26)), color = c.text, textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else null)
        if (lede != null) Text(lede, style = LovenceTheme.type.callout, color = c.text2, textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else null)
    }
}
