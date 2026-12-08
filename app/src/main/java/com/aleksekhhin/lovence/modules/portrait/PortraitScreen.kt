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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/** Portrait of Your Future Love (prototype 20 / 23 / 24, iOS `RDPortraitView` after MT-113): seven questions, who to draw, then an AI pencil sketch on top of the written portrait. */
@Composable
fun PortraitScreen(vm: PortraitViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val step by vm.step.collectAsStateWithLifecycle()
    val answers by vm.answers.collectAsStateWithLifecycle()
    val stage by vm.stage.collectAsStateWithLifecycle()
    val gender by vm.gender.collectAsStateWithLifecycle()
    val sketch by vm.sketch.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val total = vm.totalSteps
    // The system Back gesture does what the arrow in the bar does — one step back inside the quiz,
    // not out of it. While the sketch is being drawn it does nothing at all: that request is
    // already paid for, and a stray swipe must not throw it away (the bar shows no arrow there
    // either). Found on the emulator: Back on step 8 dropped straight to Home.
    androidx.activity.compose.BackHandler(enabled = step is PortraitStep.Question || step is PortraitStep.Gender || step is PortraitStep.Loading) {
        if (step != PortraitStep.Loading) vm.back()
    }
    var saveState by remember { mutableStateOf(SaveState.Idle) }
    fun save() {
        val image = (sketch as? SketchState.Ready)?.image ?: return
        if (saveState != SaveState.Idle) return
        saveState = SaveState.Saving
        scope.launch {
            val ok = saveSketch(ctx, image)
            if (ok) vm.saved()
            saveState = if (ok) SaveState.Saved else SaveState.Failed
            delay(SAVE_FEEDBACK_MS)
            saveState = SaveState.Idle
        }
    }
    // Android 8 and 9 still want the storage permission for MediaStore; 10+ never asks.
    val storagePermission = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save() else scope.launch { saveState = SaveState.Failed; delay(SAVE_FEEDBACK_MS); saveState = SaveState.Idle }
    }
    val onSave = {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) save()
        else storagePermission.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
    }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            when (val s = step) {
                PortraitStep.Intro -> NavBar(stringResource(R.string.portrait_nav), NavLeading.Back, vm::back)
                is PortraitStep.Question -> Column {
                    NavBar(stringResource(R.string.portrait_step_of, s.index + 1, total), NavLeading.Back, vm::back)
                    Track(((s.index + 1).toFloat() / total), Modifier.padding(horizontal = AppSpacing.md).padding(bottom = 8.dp))
                }
                PortraitStep.Gender -> Column {
                    NavBar(stringResource(R.string.portrait_step_of, total, total), NavLeading.Back, vm::back)
                    Track(1f, Modifier.padding(horizontal = AppSpacing.md).padding(bottom = 8.dp))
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
                        PortraitStep.Gender -> {
                            PageHeader(stringResource(R.string.portrait_gender_title), stringResource(R.string.portrait_pick_closest))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PortraitGender.entries.forEach { g -> OptionRow(stringResource(g.titleRes), gender == g, { vm.pickGender(g) }) }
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
                            SketchCard(sketch, saveState, vm::retrySketch, onSave)
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    DockSpacer(if (s is PortraitStep.Question || s is PortraitStep.Gender) 1 else 2)
                }
            }
        }
        BottomDock {
            when (val s = step) {
                PortraitStep.Intro -> { AppButton(stringResource(R.string.portrait_start), vm::start); AppButton(stringResource(R.string.palm_maybe_later), vm::finish, variant = ButtonVariant.Quiet) }
                is PortraitStep.Question -> {
                    val picked = answers.containsKey(vm.questions[s.index].id)
                    AppButton(stringResource(when { !picked -> R.string.portrait_waiting; else -> R.string.common_continue }), vm::next, state = if (picked) com.aleksekhhin.lovence.ui.components.ButtonState.Default else com.aleksekhhin.lovence.ui.components.ButtonState.Waiting)
                }
                PortraitStep.Gender -> {
                    val picked = gender != null
                    AppButton(stringResource(if (picked) R.string.portrait_draw else R.string.portrait_waiting), vm::draw, state = if (picked) com.aleksekhhin.lovence.ui.components.ButtonState.Default else com.aleksekhhin.lovence.ui.components.ButtonState.Waiting)
                }
                PortraitStep.Loading -> Unit
                is PortraitStep.Result -> {
                    val a = PortraitCatalog.text(s.archetype)
                    val caption = "${a.title}\n\n${a.summary}"
                    AppButton(stringResource(R.string.portrait_finish), vm::finish)
                    // The sketch with the words as its caption once it is drawn, the words alone until then (iOS).
                    AppButton(stringResource(R.string.portrait_share), {
                        vm.shared()
                        val image = (sketch as? SketchState.Ready)?.image
                        if (image != null) scope.launch { shareSketch(ctx, image, caption) } else shareText(ctx, caption)
                    }, variant = ButtonVariant.Quiet)
                }
            }
        }
    }
}

private enum class SaveState { Idle, Saving, Saved, Failed }

/** How long "Saved!" / "Couldn't save" stays before the button is itself again (iOS, 1.6 s). */
private const val SAVE_FEEDBACK_MS = 1_600L

/**
 * The sketch on top of the result (iOS `RDPortraitSketchCard`, Figma 40): the drawing, the wait
 * for it, or "couldn't draw" with one more try. The frame keeps the picture's 3:4 in every state,
 * so nothing below it moves when the drawing lands.
 */
@Composable
private fun SketchCard(sketch: SketchState, saveState: SaveState, onRetry: () -> Unit, onSave: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(AppShapes.lg).background(c.paper)) {
            AnimatedContent(sketch, transitionSpec = { fadeIn(tween(AppMotion.STANDARD)) togetherWith fadeOut(tween(AppMotion.FAST)) }, label = "sketch") { state ->
                when (state) {
                    is SketchState.Ready -> Box(Modifier.fillMaxSize()) {
                        Image(state.image.asImageBitmap(), stringResource(R.string.portrait_sketch_label), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        val label = stringResource(when (saveState) { SaveState.Saved -> R.string.portrait_saved; SaveState.Failed -> R.string.portrait_save_failed; else -> R.string.portrait_save })
                        Box(
                            Modifier.align(Alignment.BottomEnd).padding(12.dp).size(48.dp).clip(CircleShape).background(c.surface.copy(alpha = 0.92f))
                                .clickableWithHaptics(enabled = saveState == SaveState.Idle, onClick = onSave),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (saveState) {
                                SaveState.Saving -> CircularProgressIndicator(Modifier.size(20.dp), color = c.text, strokeWidth = 2.dp)
                                SaveState.Saved -> Icon(Icons.Default.Check, label, tint = c.text, modifier = Modifier.size(22.dp))
                                SaveState.Failed -> Icon(Icons.Default.ErrorOutline, label, tint = c.text, modifier = Modifier.size(22.dp))
                                SaveState.Idle -> Icon(Icons.Default.Download, label, tint = c.text, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                    SketchState.Drawing -> Column(Modifier.fillMaxSize().padding(AppSpacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
                        CircularProgressIndicator(Modifier.size(28.dp), color = c.accent, strokeWidth = 3.dp)
                        Text(stringResource(R.string.portrait_sketch_drawing), style = t.body, color = c.text2, textAlign = TextAlign.Center)
                    }
                    SketchState.Failed -> Column(Modifier.fillMaxSize().padding(AppSpacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
                        Image(painterResource(R.drawable.sticker_portrait), null, Modifier.size(88.dp))
                        Text(stringResource(R.string.portrait_sketch_failed), style = t.body, color = c.text2, textAlign = TextAlign.Center)
                        AppButton(stringResource(R.string.portrait_sketch_retry), onRetry, variant = ButtonVariant.Tertiary)
                    }
                    SketchState.Idle -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(painterResource(R.drawable.sticker_portrait), null, Modifier.size(88.dp))
                    }
                }
            }
        }
        if (sketch is SketchState.Ready) Text(stringResource(R.string.portrait_sketch_note), style = t.footnote, color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
