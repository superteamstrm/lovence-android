package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.unit.sp
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp

enum class Mood(val labelRes: Int, val faceRes: Int) {
    Hopeful(R.string.mood_hopeful, R.drawable.mood_hopeful), Calm(R.string.mood_calm, R.drawable.mood_calm),
    Uncertain(R.string.mood_uncertain, R.drawable.mood_uncertain), Tired(R.string.mood_tired, R.drawable.mood_tired), Sad(R.string.mood_sad, R.drawable.mood_sad),
}

/** Home mood check-in: five faces → once picked, collapses to a chip with "change" (prototype Home.html). */
@Composable
fun MoodSection(selected: Mood?, onPick: (Mood?) -> Unit, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    // The chip keeps animating out after "change" set `selected` to null — keep the last mood for that frame (measured NPE).
    var lastMood by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(selected) }
    if (selected != null) lastMood = selected
    AnimatedContent(selected != null, transitionSpec = { fadeIn(AppMotion.standard()) togetherWith fadeOut(AppMotion.standard()) }, label = "mood", modifier = modifier) { picked ->
        if (!picked) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(stringResource(R.string.home_mood_question))
            Row(Modifier.fillMaxWidth().semantics { }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Mood.entries.forEach { m ->
                    val on = m == selected
                    val bg by animateColorAsState(if (on) c.tint else Color.Transparent, AppMotion.fast(), label = "moodBg")
                    Column(
                        Modifier.weight(1f).background(bg, AppShapes.md).border(2.dp, if (on) c.accent else Color.Transparent, AppShapes.md).clip(AppShapes.md)
                            .clickableWithHaptics(role = Role.RadioButton) { onPick(m) }.semantics { this.selected = on }
                            .padding(top = 8.dp, bottom = 6.dp, start = 2.dp, end = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(painterResource(m.faceRes), null, Modifier.size(31.sdp))
                        // The five slots split the row evenly, so a label has ~63 dp whatever the face
                        // size is. English fits; "Hoffnungsvoll", "Rauhallinen" and the Indic words do
                        // not, and a plain Text would clip them mid-word with no ellipsis. Shrink first,
                        // as iOS does with minimumScaleFactor — the words themselves were shortened too.
                        BasicText(
                            stringResource(m.labelRes),
                            style = LovenceTheme.type.footnote.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (on) c.accentText else c.text2,
                                textAlign = TextAlign.Center,
                            ),
                            maxLines = 1,
                            autoSize = TextAutoSize.StepBased(minFontSize = 8.ssp, maxFontSize = 10.ssp, stepSize = 1.sp),
                        )
                    }
                }
            }
        } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            SectionTitle(stringResource(R.string.home_mood_today))
            Row(Modifier.height(40.dp).background(c.tint, AppShapes.pill).padding(start = 12.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource((selected ?: lastMood ?: Mood.Calm).labelRes), style = LovenceTheme.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                TextLink(stringResource(R.string.home_mood_change), { onPick(null) }, small = true)
            }
        }
    }
}

/** `.strip`: five stage dots on a dashed line (Profile), first = now. */
@Composable
fun StageStrip(current: Int, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    val dash = c.tintStrong
    Box(modifier.fillMaxWidth().height(24.dp)) {
        Box(Modifier.align(Alignment.Center).fillMaxWidth(0.8f).height(2.dp).drawBehind {
            drawLine(dash, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
        })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            repeat(5) { i ->
                val now = i == current; val done = i < current
                Box(
                    Modifier.size(24.dp).background(if (now) c.accent else if (done) c.tintStrong else c.surface, androidx.compose.foundation.shape.CircleShape)
                        .border(1.dp, if (now) c.accent else if (done) c.tintStrong else c.divider, androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (now) Box(Modifier.size(8.dp).background(Color.White, androidx.compose.foundation.shape.CircleShape)) }
            }
        }
    }
}
