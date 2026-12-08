package com.aleksekhhin.lovence.modules.palm

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.palm.PalmSection
import com.aleksekhhin.lovence.domain.palm.PalmSide
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel

/** Prototype `.lines .palm .pt`: the three numbered points, as fractions of the palm image (382×600). */
private data class LinePoint(val x: Float, val y: Float)
private val INTRO_POINTS = listOf(LinePoint(.157f, .527f), LinePoint(.615f, .497f), LinePoint(.458f, .767f))
private val RESULT_POINTS = listOf(LinePoint(.157f, .575f), LinePoint(.615f, .50f), LinePoint(.47f, .767f))
private val LINE_TITLES = listOf(R.string.palm_line_heart, R.string.palm_line_head, R.string.palm_line_life)

/** Love Palm (prototype 22 Love Palm / 44 Palm photo / 25 Palm reading): consent → photo → three line readings, synthesis behind Plus. */
@Composable
fun LovePalmScreen(vm: LovePalmViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val step by vm.step.collectAsStateWithLifecycle()
    val side by vm.side.collectAsStateWithLifecycle()
    val stage by vm.stage.collectAsStateWithLifecycle()
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { vm.photoTaken(it) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { vm.photoPicked(it) }
    val isResult = step is PalmStep.Result
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(if (isResult) "" else stringResource(R.string.palm_title), if (isResult) NavLeading.Close else NavLeading.Back, if (isResult) vm::finish else vm::back)
            AnimatedContent(step::class, transitionSpec = { fadeIn(androidx.compose.animation.core.tween(AppMotion.STANDARD)) togetherWith fadeOut(androidx.compose.animation.core.tween(AppMotion.FAST)) }, label = "palm") { _ ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                    when (val s = step) {
                        PalmStep.Intro -> {
                            PageHeader(stringResource(R.string.palm_lead), stringResource(R.string.palm_body))
                            PalmLines(R.drawable.palm_lines, INTRO_POINTS, selected = null, onSelect = null)
                            Text(stringResource(R.string.palm_lines_caption), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            NoteRow(Icons.Default.Lock, c.sageText, c.surface2, stringResource(R.string.palm_consent_b), stringResource(R.string.palm_consent))
                        }
                        PalmStep.Capture -> {
                            PageHeader(stringResource(R.string.palm_capture_lead), stringResource(R.string.palm_capture_body))
                            Box(Modifier.fillMaxWidth().height(300.dp).clip(AppShapes.lg).background(Color(0xFF3A302A))) {
                                Image(painterResource(R.drawable.palm_guide), null, Modifier.align(Alignment.Center).offset(y = (-12).dp).height(220.dp))
                                Text(stringResource(R.string.palm_capture_hint), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = Color(0xFFF6EDE2), textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp))
                            }
                            Row(Modifier.fillMaxWidth().background(c.surface2, RoundedCornerShape(12.dp)).padding(3.dp)) {
                                PalmSide.entries.forEach { ps ->
                                    val on = side == ps
                                    Box(Modifier.weight(1f).height(34.dp).background(if (on) c.surface else Color.Transparent, RoundedCornerShape(9.dp)).clip(RoundedCornerShape(9.dp)).clickableWithHaptics(useDefaultIndication = false) { vm.pickSide(ps) }, contentAlignment = Alignment.Center) {
                                        Text(stringResource(ps.labelRes), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (on) c.text else c.textMuted)
                                    }
                                }
                            }
                            Text(stringResource(R.string.palm_used_once), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        is PalmStep.Review -> {
                            PageHeader(stringResource(R.string.palm_review_title), stringResource(R.string.palm_review_sub))
                            Image(s.photo.asImageBitmap(), null, Modifier.fillMaxWidth().aspectRatio(0.8f).clip(AppShapes.lg), contentScale = ContentScale.Crop)
                            Text(stringResource(R.string.palm_used_once), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        is PalmStep.Loading -> {
                            Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Image(painterResource(R.drawable.palm_traced), null, Modifier.height(160.dp))
                                Text(stringResource(R.string.palm_loading_title), style = t.displayM, color = c.text, textAlign = TextAlign.Center)
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LoadingStep(0, stage, if (stage > 0) R.string.palm_stage_heart_done else R.string.palm_stage_heart, null)
                                    LoadingStep(1, stage, R.string.palm_stage_head, R.string.palm_stage_head_sub)
                                    LoadingStep(2, stage, R.string.palm_stage_life, null)
                                    LoadingStep(3, stage, R.string.palm_stage_deleted, R.string.palm_stage_deleted_sub)
                                }
                                Text(stringResource(R.string.palm_loading_sub), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center)
                            }
                        }
                        is PalmStep.Error -> {
                            PageHeader(stringResource(if (s.refused) R.string.palm_error_refused else R.string.palm_error_network), stringResource(if (s.refused) R.string.palm_error_refused_body else R.string.palm_error_network_body))
                        }
                        is PalmStep.Result -> {
                            var line by rememberSaveable { mutableIntStateOf(0) }
                            PageHeader(stringResource(R.string.palm_result_lead), stringResource(R.string.palm_result_sub))
                            PalmLines(R.drawable.palm_traced, RESULT_POINTS, selected = line, onSelect = { line = it })
                            val sec = s.reading.lines[line]
                            ReadingCard(stringResource(LINE_TITLES[line]), sec)
                            ReadingCard(stringResource(R.string.palm_plus_together), s.reading.together)
                            ReadingCard(stringResource(R.string.palm_plus_question), s.reading.question)
                            Text(stringResource(R.string.palm_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    DockSpacer(if (isResult) 1 else 2)
                }
            }
        }
        BottomDock {
            when (val s = step) {
                PalmStep.Intro -> { AppButton(stringResource(R.string.palm_start), vm::start); AppButton(stringResource(R.string.palm_maybe_later), vm::finish, variant = ButtonVariant.Quiet) }
                PalmStep.Capture -> { AppButton(stringResource(R.string.palm_take_photo), { camera.launch(null) }); AppButton(stringResource(R.string.palm_choose_photo), { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, variant = ButtonVariant.Quiet) }
                is PalmStep.Review -> { AppButton(stringResource(R.string.palm_use_photo), { vm.usePhoto(s.photo) }); AppButton(stringResource(R.string.palm_retake), vm::retake, variant = ButtonVariant.Quiet) }
                is PalmStep.Loading -> AppButton(stringResource(R.string.palm_cancel_delete), vm::cancel, variant = ButtonVariant.Quiet)
                is PalmStep.Error -> { if (!s.refused) AppButton(stringResource(R.string.common_try_again), { vm.read(s.photo) }); AppButton(stringResource(R.string.palm_retake), vm::retake, variant = if (s.refused) ButtonVariant.Primary else ButtonVariant.Quiet) }
                is PalmStep.Result -> Unit
            }
        }
    }
}

/** `.lines`: 200dp band with a tint→beige gradient, the palm centred (height − 16dp, 382:600) and numbered points on it. Tappable on the result. */
@Composable
private fun PalmLines(image: Int, points: List<LinePoint>, selected: Int?, onSelect: ((Int) -> Unit)?) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val h = 200.dp; val palmH = h - 16.dp; val palmW: Dp = palmH * 382f / 600f; val dot = 24.dp
    Box(Modifier.fillMaxWidth().height(h).clip(AppShapes.lg).background(Brush.linearGradient(listOf(c.tint2, c.beige))).border(1.dp, c.divider, AppShapes.lg), contentAlignment = Alignment.Center) {
        Box(Modifier.size(palmW, palmH)) {
            Image(painterResource(image), null, Modifier.fillMaxSize())
            points.forEachIndexed { i, p ->
                val on = selected == i
                Box(Modifier.offset(x = palmW * p.x - dot / 2, y = palmH * p.y - dot / 2).size(dot).background(c.surface, CircleShape).border(if (on) 3.dp else 2.dp, c.accentWarm, CircleShape)
                    .then(if (onSelect != null) Modifier.clip(CircleShape).clickableWithHaptics(useDefaultIndication = false) { onSelect(i) } else Modifier), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.accentText)
                }
            }
        }
    }
}

/** `.card.sage` panel: line name, the one-line reading in bold, the reflection under it. */
@Composable
private fun ReadingCard(header: String, sec: PalmSection) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    SurfaceCard(kind = SurfaceKind.Sage) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(header, style = t.displayM, color = c.text)
            Text(sec.title, style = t.body.copy(fontWeight = FontWeight.SemiBold), color = c.text)
            Text(sec.description, style = t.body, color = c.text)
        }
    }
}

/** `.consent` / `.plus-note`: icon column + bold lead-in and text. */
@Composable
private fun NoteRow(icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color, bg: Color, bold: String, text: String, large: Boolean = false) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Row(Modifier.fillMaxWidth().background(bg, AppShapes.md).padding(if (bg == Color.Transparent) 0.dp else 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(if (large) 20.dp else 16.dp).padding(top = if (large) 0.dp else 1.dp))
        Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.text)) { append(bold) }; append(" "); append(text) },
            style = if (large) t.body else t.footnote.copy(fontWeight = FontWeight.Normal), color = if (large) c.text else c.text2, modifier = Modifier.weight(1f))
    }
}

/** `.step`: numbered circle (done = accent warm, now = accent), title, optional sub line. */
@Composable
private fun LoadingStep(i: Int, stage: Int, title: Int, sub: Int?) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val done = i < stage; val now = i == stage
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(28.dp).background(when { done -> c.accentWarm; now -> c.accent; else -> c.surface2 }, CircleShape), contentAlignment = Alignment.Center) {
            if (done) Icon(Icons.Default.Check, null, tint = c.onAccent, modifier = Modifier.size(14.dp)) else Text("·", style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (now) c.onAccent else c.text2)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = t.callout.copy(fontWeight = FontWeight.Medium), color = if (done || now) c.text else c.textMuted)
            if (sub != null) Text(stringResource(sub), style = t.footnote.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
        }
    }
}
