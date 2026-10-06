package com.aleksekhhin.lovence.modules.journal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.Mood
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SectionTitle
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 19 Patterns report v2 — coach narrative on a sage band, hour chart, mood faces on a valence line, thoughts, space kept, one action. */
@Composable
fun PatternsScreen(nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var seg by rememberSaveable { mutableIntStateOf(0) }
    var later by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.profile_patterns), NavLeading.Back, nav::goBack) {
            Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics { }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Share, stringResource(R.string.milestone_share), tint = c.text, modifier = Modifier.size(20.dp)) }
        }
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Row(Modifier.fillMaxWidth().background(c.surface2, AppShapes.paper).padding(3.dp)) {
                    listOf(R.string.pt_seg_week, R.string.pt_seg_month, R.string.pt_seg_since).forEachIndexed { i, r ->
                        val on = seg == i
                        Box(Modifier.weight(1f).height(34.dp).background(if (on) c.surface else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(9.dp)).clip(RoundedCornerShape(9.dp)).clickableWithHaptics(useDefaultIndication = false) { seg = i }, contentAlignment = Alignment.Center) {
                            Text(stringResource(r, "2 Sep"), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (on) c.text else c.textMuted)
                        }
                    }
                }
                PageHeader(stringResource(R.string.pt_h1, "8–14 Sep"), stringResource(R.string.pt_lede))
            }
            Column(Modifier.fillMaxWidth().background(c.sageStrong).padding(horizontal = AppSpacing.md, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("A steadier week than it felt like.", style = t.displayM, color = c.text)
                Text("Five SOS moments, all after 10 pm, none ended in a message. Mood climbed from Tuesday. The same thought came back three times. Each time you talked it down faster.", style = t.body.copy(lineHeight = 19.ssp), color = c.text)
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Column {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(stringResource(R.string.pt_when_it_hits)); Text(stringResource(R.string.pt_sos_journal_by_hour), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    SurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HourChart()
                            Text(stringResource(R.string.pt_peak_note), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                        }
                    }
                }
                Column {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(stringResource(R.string.pt_how_heart_felt)); Text(stringResource(R.string.pt_checkins, 7, 7), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    MoodLine()
                }
                Column {
                    SectionHeader(stringResource(R.string.pt_thoughts_back), stringResource(R.string.pt_journal_link), { nav.navigate(Route.ThoughtJournal) })
                    Column {
                        ThoughtLine("“They’re talking to someone new”", "Mind reading · 3×", "faster each time") { nav.navigate(Route.ThoughtJournal) }
                        ThoughtLine("“Mornings will always feel like this”", "Catastrophising · 1×", null) { nav.navigate(Route.ThoughtJournal) }
                    }
                }
                Column {
                    SectionHeader(stringResource(R.string.pt_space_kept), stringResource(R.string.pt_nocontact_link), { nav.navigate(Route.NoContact) })
                    Row(Modifier.fillMaxWidth().background(c.sageSoft, AppShapes.lg).padding(vertical = 16.dp, horizontal = 4.dp)) {
                        listOf("6/7" to R.string.pt_contact_free, "2" to R.string.pt_urges_held, "0" to R.string.pt_messages_sent).forEachIndexed { i, (n, l) ->
                            if (i > 0) Box(Modifier.width(1.dp).height(44.dp).background(c.sageText.copy(alpha = .22f)))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(n, style = t.displayL.copy(fontSize = 24.ssp, lineHeight = 27.ssp), color = c.sageText)
                                Text(stringResource(l), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.sageText, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
                AnimatedContent(later, transitionSpec = { fadeIn(AppMotion.standard()) togetherWith fadeOut(AppMotion.standard()) }, label = "ptAction") { isLater ->
                    if (!isLater) Column(Modifier.fillMaxWidth().background(c.accent, AppShapes.lg).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.pt_one_thing), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.onAccent)
                        Text("Move the 30-day plan task to 21:30 — before the peak, not during it.", style = t.callout, color = c.tint2)
                        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.height(44.dp).background(c.surface, AppShapes.pill).clip(AppShapes.pill).clickableWithHaptics { }.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.pt_set_it), style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.accentText) }
                            Box(Modifier.height(44.dp).clip(AppShapes.pill).clickableWithHaptics(useDefaultIndication = false) { later = true }.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.pt_not_now), style = t.subhead, color = c.onAccent) }
                        }
                    } else Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.pt_keep_week), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.weight(1f))
                        TextLink(stringResource(R.string.pt_undo), { later = false }, small = true)
                    }
                }
                Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(painterResource(R.drawable.sprig_olive_small), null, Modifier.size(40.dp, 31.dp).alpha(.9f))
                    Text("You checked in all seven days, hard nights included. That counts for more than any number here.", style = t.yourWordsList, color = c.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.pt_signature), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                }
                Text(stringResource(R.string.pt_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
            }
        }
    }
}

/** `.pt-chart`: 24 columns, one clay tone, height = count; sage track under the baseline = quiet hours 22:00–08:00. */
@Composable
private fun HourChart() {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val values = mapOf(0 to .20f, 1 to .08f, 7 to .15f, 8 to .25f, 9 to .10f, 12 to .08f, 18 to .12f, 19 to .20f, 20 to .35f, 21 to .55f, 22 to 1f, 23 to .80f)
    Column {
        Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
            repeat(24) { h ->
                val v = values[h] ?: 0f
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                    if (h == 8) Text("new", style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.accentText, softWrap = false, modifier = Modifier.align(Alignment.TopCenter).wrapContentWidth(unbounded = true).offset(y = (76 * (1 - .25f) - 18).dp))
                    if (v > 0) Box(Modifier.fillMaxWidth().fillMaxHeight(v).background(c.accentWarm, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
        Row(Modifier.fillMaxWidth().padding(top = 6.dp).height(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(24) { h -> Box(Modifier.weight(1f).fillMaxHeight().background(if (h < 8 || h >= 22) c.sageText else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(2.dp))) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("0", "6", "12", "18", "23").forEach { Text(it, style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted) }
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.NightsStay, null, tint = c.sageText, modifier = Modifier.size(12.dp))
            Text(stringResource(R.string.pt_quiet_legend), style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.sageText)
        }
    }
}

/** `.pt-mood`: seven faces on a dashed valence line (hopeful top, sad bottom). */
@Composable
private fun MoodLine() {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val days = listOf(Mood.Sad to 0, Mood.Tired to 1, Mood.Uncertain to 2, Mood.Tired to 1, Mood.Calm to 3, Mood.Calm to 3, Mood.Hopeful to 4)
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Box(Modifier.fillMaxWidth()) {
        val sage = c.sage
        Canvas(Modifier.fillMaxWidth().height(72.dp)) {
            val stepX = size.width / 7f
            val path = Path()
            days.forEachIndexed { i, (_, lvl) -> val x = stepX * i + stepX / 2; val y = 16.dp.toPx() + (4 - lvl) * 10.dp.toPx(); if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
            drawPath(path, sage, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))))
        }
        Row(Modifier.fillMaxWidth()) {
            days.forEachIndexed { i, (m, lvl) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(m.faceRes), stringResource(m.labelRes), Modifier.padding(top = ((4 - lvl) * 10).dp).size(32.dp))
                    Spacer(Modifier.height((lvl * 10).dp))
                    Text(labels[i], style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun ThoughtLine(quote: String, meta: String, tag: String?, onClick: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column {
        Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
        Row(Modifier.fillMaxWidth().clickableWithHaptics(useDefaultIndication = false, onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(quote, style = t.yourWordsList, color = c.text)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(meta, style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    if (tag != null) Tag(tag, TagTone.Sage)
                }
            }
            Icon(Icons.Default.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
