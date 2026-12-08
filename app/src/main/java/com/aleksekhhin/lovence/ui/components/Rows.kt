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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp

/** `.card.row`: 48 sticker · title 15/20 · sub 13/18 · chevron; `.sos-row` is blush. */
@Composable
fun SupportRow(title: String, subtitle: String, stickerRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier, blush: Boolean = false) {
    val c = LovenceTheme.colors
    SurfaceCard(modifier, kind = if (blush) SurfaceKind.Blush else SurfaceKind.Paper, padding = false) {
        Row(
            Modifier.fillMaxWidth().clickableWithHaptics(onClick = onClick).heightIn(min = 56.dp).padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painterResource(stickerRes), null, Modifier.size(40.dp), contentScale = ContentScale.Fit)
            Column(Modifier.weight(1f)) {
                Text(title, style = LovenceTheme.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                Text(subtitle, style = LovenceTheme.type.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}

/** `.card.course`: 112 px photo left, title + caption right. */
@Composable
fun CourseCard(title: String, caption: String, coverRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    SurfaceCard(modifier, padding = false) {
        Row(Modifier.fillMaxWidth().clickableWithHaptics(onClick = onClick).height(73.sdp)) {
            Image(painterResource(coverRes), null, Modifier.width(85.sdp).fillMaxHeight(), contentScale = ContentScale.Crop)
            Box(Modifier.width(1.dp).fillMaxHeight().background(c.divider))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.Center) {
                Text(title, style = LovenceTheme.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(caption, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** `.card.tile`: 2-up course tile, 96 px photo, title 14/18 + caption. */
@Composable
fun CourseTile(title: String, caption: String, coverRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    SurfaceCard(modifier, padding = false) {
        Column(Modifier.fillMaxWidth().clickableWithHaptics(onClick = onClick)) {
            Image(painterResource(coverRes), null, Modifier.fillMaxWidth().height(73.sdp), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
            Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = LovenceTheme.type.subhead.copy(fontSize = 11.ssp, lineHeight = 14.ssp, fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(caption, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
            }
        }
    }
}

/** `.program` card in the horizontal strip: tag, name (2 lines), progress bar, "Day n of m" · status. */
@Composable
fun ProgramCard(name: String, tag: String, progress: Float, dayLine: String, status: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    SurfaceCard(modifier.width(128.sdp), padding = false) {
        Column(Modifier.clickableWithHaptics(onClick = onClick).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag(tag, TagTone.Sage)
            Text(name, style = LovenceTheme.type.subhead.copy(fontSize = 11.ssp, lineHeight = 14.ssp, fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Track(progress)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                Text(dayLine, style = LovenceTheme.type.caption, color = c.textMuted, modifier = Modifier.weight(1f))
                Text(status, style = LovenceTheme.type.caption.copy(fontWeight = FontWeight.SemiBold), color = c.accentText, textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
        }
    }
}

/** `.track`: 4 dp bar; the fill is a scale from the leading edge, never a width animation. */
@Composable
fun Track(progress: Float, modifier: Modifier = Modifier, height: androidx.compose.ui.unit.Dp = 4.dp) {
    val c = LovenceTheme.colors
    Box(modifier.fillMaxWidth().height(height).background(c.tint, RoundedCornerShape(height / 2))) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().background(c.accentWarm, RoundedCornerShape(height / 2)))
    }
}

enum class TaskState { Done, Todo, Paused }

/** `.task`: 28 dp state circle · program line · task text · meta · chevron, hairline between rows. */
@Composable
fun TaskRow(program: String, text: String, meta: String, state: TaskState, onClick: () -> Unit, first: Boolean = false) {
    val c = LovenceTheme.colors
    Column {
        if (!first) Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
        Row(Modifier.fillMaxWidth().clickableWithHaptics(useDefaultIndication = false, onClick = onClick).padding(top = if (first) 4.dp else 12.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.padding(top = 2.dp).size(28.dp).background(if (state == TaskState.Done) c.accentWarm else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.CircleShape)
                    .then(if (state == TaskState.Done) Modifier else Modifier.dashedOrSolidBorder(dashed = state == TaskState.Paused, color = if (state == TaskState.Paused) c.divider else c.tintStrong)),
                contentAlignment = Alignment.Center,
            ) { if (state == TaskState.Done) Icon(Icons.Default.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp)) }
            Column(Modifier.weight(1f)) {
                Text(program, style = LovenceTheme.type.caption.copy(fontWeight = FontWeight.SemiBold), color = c.accentText)
                Text(
                    text, style = LovenceTheme.type.subhead.copy(textDecoration = if (state == TaskState.Done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null),
                    color = if (state == TaskState.Done) c.textMuted else c.text, modifier = Modifier.padding(top = 2.dp),
                )
                Text(meta, style = LovenceTheme.type.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.padding(top = 4.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.padding(top = 6.dp).size(18.dp))
        }
    }
}

private fun Modifier.dashedOrSolidBorder(dashed: Boolean, color: androidx.compose.ui.graphics.Color): Modifier = drawBehind {
    val stroke = 2.dp.toPx()
    drawCircle(color, radius = size.minDimension / 2 - stroke / 2, style = Stroke(stroke, pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6f, 5f)) else null))
}

/** `.srow`: settings row — 24 icon · title (+ sub) · value · chevron, hairline between rows. */
@Composable
fun SettingsRow(title: String, icon: ImageVector, onClick: () -> Unit, subtitle: String? = null, value: String? = null, chevron: Boolean = true, first: Boolean = false, danger: Boolean = false, trailing: (@Composable () -> Unit)? = null) {
    val c = LovenceTheme.colors
    Column {
        if (!first) Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
        Row(Modifier.fillMaxWidth().clickableWithHaptics(onClick = onClick).heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, tint = c.text2, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = LovenceTheme.type.callout.copy(fontWeight = FontWeight.Medium), color = if (danger) c.accentStrong else c.text)
                if (subtitle != null) Text(subtitle, style = LovenceTheme.type.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
            }
            if (value != null) Text(value, style = LovenceTheme.type.subhead, color = c.textMuted)
            if (trailing != null) trailing()
            if (chevron) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}

/** `.switch`: 44×26 pill, knob 20, animated; `status` = indicator only. */
@Composable
fun AppSwitch(checked: Boolean, onChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    val bg by animateColorAsState(if (checked) c.accentWarm else c.tintStrong, AppMotion.fast(), label = "switchBg")
    val knobX by androidx.compose.animation.core.animateDpAsState(if (checked) 21.dp else 3.dp, AppMotion.fast(), label = "knob")
    Box(
        modifier.size(44.dp, 26.dp).background(bg, AppShapes.pill).clip(AppShapes.pill)
            .then(if (onChange != null) Modifier.clickableWithHaptics(role = androidx.compose.ui.semantics.Role.Switch) { onChange(!checked) } else Modifier),
    ) {
        Box(Modifier.padding(start = knobX, top = 3.dp).size(20.dp).background(androidx.compose.ui.graphics.Color.White, androidx.compose.foundation.shape.CircleShape))
    }
}
