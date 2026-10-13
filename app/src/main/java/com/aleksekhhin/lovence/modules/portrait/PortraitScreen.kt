package com.aleksekhhin.lovence.modules.portrait

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.portrait.PortraitCatalog
import com.aleksekhhin.lovence.domain.portrait.Trait
import com.aleksekhhin.lovence.modules.journal.shareText
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel

/** Portrait of Your Future Love (prototype 20 Portrait · start, 23 Portrait quiz, 24 Portrait result): Plus disclosed before the quiz, words only. */
@Composable
fun PortraitScreen(vm: PortraitViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val step by vm.step.collectAsStateWithLifecycle()
    val answers by vm.answers.collectAsStateWithLifecycle()
    val stage by vm.stage.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val total = vm.questions.size
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            when (val s = step) {
                PortraitStep.Intro -> NavBar(stringResource(R.string.portrait_nav), NavLeading.Back, vm::back)
                is PortraitStep.Question -> Column {
                    NavBar(stringResource(R.string.portrait_step_of, s.index + 1, total), NavLeading.Back, vm::back)
                    Track(((s.index + 1).toFloat() / total), Modifier.padding(horizontal = AppSpacing.md).padding(bottom = 8.dp))
                }
                PortraitStep.Loading -> NavBar("", NavLeading.None, {})
                is PortraitStep.Result -> NavBar("", NavLeading.Close, vm::finish)
            }
            AnimatedContent(step, transitionSpec = { fadeIn(tween(AppMotion.STANDARD)) togetherWith fadeOut(tween(AppMotion.FAST)) }, label = "portrait") { s ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                    when (s) {
                        PortraitStep.Intro -> {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(painterResource(R.drawable.sticker_portrait), null, Modifier.size(96.dp).padding(bottom = 6.dp))
                                PageHeader(stringResource(R.string.portrait_lead), stringResource(R.string.portrait_body), center = true)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Benefit(Icons.Default.Schedule, stringResource(R.string.portrait_duration))
                                Benefit(Icons.Default.FormatQuote, stringResource(R.string.portrait_what_you_get))
                            }
                            Text(stringResource(R.string.portrait_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        is PortraitStep.Question -> {
                            val q = vm.questions[s.index]
                            PageHeader(q.title, stringResource(R.string.portrait_pick_closest))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                q.options.forEach { o -> OptionRow(o.title, answers[q.id] == o.id, { vm.answer(q.id, o.id) }) }
                            }
                        }
                        PortraitStep.Loading -> {
                            Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Image(painterResource(R.drawable.sticker_portrait), null, Modifier.size(120.dp))
                                PageHeader(stringResource(R.string.portrait_loading_title), stringResource(R.string.portrait_loading_sub), center = true)
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(R.string.portrait_stage1, R.string.portrait_stage2, R.string.portrait_stage3).forEachIndexed { i, res -> StageRow(i, stage, stringResource(res)) }
                                }
                                Track((stage / 3f).coerceAtLeast(.1f), Modifier.fillMaxWidth(.5f))
                            }
                        }
                        is PortraitStep.Result -> {
                            val a = PortraitCatalog.text(s.archetype)
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Image(painterResource(R.drawable.sticker_portrait), null, Modifier.size(96.dp))
                                Text(stringResource(R.string.portrait_match_type), style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.sageText)
                                Text(a.title, style = t.displayL, color = c.text, textAlign = TextAlign.Center)
                                Text(a.summary, style = t.body, color = c.text2, textAlign = TextAlign.Center)
                            }
                            // Free part: the first quality, as the prototype's lead + paragraph.
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(a.qualities.first().title, style = t.displayM.copy(fontSize = 20.ssp, lineHeight = 28.ssp, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Medium), color = c.text2)
                                Text(a.qualities.first().description, style = t.body.copy(fontSize = 17.ssp, lineHeight = 26.ssp), color = c.text)
                            }
                            // Their own answer, quoted (prototype `.answers .solo`).
                            vm.questions.getOrNull(3)?.let { q -> q.options.firstOrNull { it.id == answers[q.id] }?.let { o ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(q.title, style = t.footnote.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                                    Text("“${o.title}”", style = t.yourWordsList, color = c.text)
                                }
                            } }
                            val sections = listOf(R.string.portrait_sec_qualities to a.qualities.drop(1), R.string.portrait_sec_healthy to a.healthyLove, R.string.portrait_sec_red_flags to a.redFlags)
                            sections.forEach { (res, traits) ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(res), style = t.displayM, color = c.text)
                                    traits.forEach { TraitRow(it) }
                                }
                            }
                            Text(stringResource(R.string.portrait_result_footer), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    DockSpacer(if (s is PortraitStep.Question) 1 else 2)
                }
            }
        }
        BottomDock {
            when (val s = step) {
                PortraitStep.Intro -> { AppButton(stringResource(R.string.portrait_start), vm::start); AppButton(stringResource(R.string.palm_maybe_later), vm::finish, variant = ButtonVariant.Quiet) }
                is PortraitStep.Question -> {
                    val picked = answers.containsKey(vm.questions[s.index].id)
                    AppButton(stringResource(when { !picked -> R.string.portrait_waiting; s.index == total - 1 -> R.string.portrait_write; else -> R.string.common_continue }), vm::next, state = if (picked) com.aleksekhhin.lovence.ui.components.ButtonState.Default else com.aleksekhhin.lovence.ui.components.ButtonState.Waiting)
                }
                PortraitStep.Loading -> Unit
                is PortraitStep.Result -> {
                    val a = PortraitCatalog.text(s.archetype)
                    AppButton(stringResource(R.string.portrait_finish), vm::finish)
                    AppButton(stringResource(R.string.portrait_share), { shareText(ctx, "${a.title}\n\n${a.summary}") }, variant = ButtonVariant.Quiet)
                }
            }
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, text: String) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = c.sageText, modifier = Modifier.size(18.dp).padding(top = 1.dp))
        Text(text, style = t.callout, color = c.text2, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StageRow(i: Int, stage: Int, title: String) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val done = i < stage; val now = i == stage
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(28.dp).background(when { done -> c.accentWarm; now -> c.accent; else -> c.surface2 }, CircleShape), contentAlignment = Alignment.Center) {
            if (done) Icon(Icons.Default.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp)) else Text("·", style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (now) c.onAccent else c.text2)
        }
        Text(title, style = t.callout.copy(fontWeight = FontWeight.Medium), color = if (done || now) c.text else c.textMuted)
    }
}

/** iOS `RDExpandableRow`: title with a chevron, the one-sentence explainer opens under it. */
@Composable
private fun TraitRow(trait: Trait) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var open by rememberSaveable(trait.title) { mutableStateOf(false) }
    SurfaceCard {
        Column(Modifier.clickableWithHaptics(useDefaultIndication = false) { open = !open }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(trait.title, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ExpandMore, null, tint = c.textMuted, modifier = Modifier.size(22.dp))
            }
            AnimatedVisibility(open) { Text(trait.description, style = t.callout, color = c.text2, modifier = Modifier.padding(top = 4.dp)) }
        }
    }
}
