package com.aleksekhhin.lovence.modules.findwords

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.findwords.WordsMode
import com.aleksekhhin.lovence.domain.findwords.WordsRequest
import com.aleksekhhin.lovence.domain.findwords.WordsTone
import com.aleksekhhin.lovence.domain.profile.Goal
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.androidx.compose.koinViewModel

/** Find the words (prototype FindWordsStart/Upload/FindWords): mode + tone → the screenshot → replies, none of them sent from here. */
@Composable
fun FindWordsScreen(vm: FindWordsViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val step by vm.step.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()
    val tone by vm.tone.collectAsStateWithLifecycle()
    val shots by vm.screenshots.collectAsStateWithLifecycle()
    val shown by vm.shown.collectAsStateWithLifecycle()
    val outcome by vm.outcome.collectAsStateWithLifecycle()
    var their by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var ctx by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { vm.addScreenshot(it) }
    val clipboard = LocalClipboardManager.current
    val title = when (step) { WordsStep.Start -> stringResource(R.string.fw_title); else -> mode?.let { stringResource(it.titleRes) } ?: stringResource(R.string.fw_title) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(title, NavLeading.Back, vm::back) { if (step == WordsStep.Start) TextLink(stringResource(R.string.fw_history), vm::openHistory, small = true) }
            AnimatedContent(step::class, transitionSpec = { fadeIn(androidx.compose.animation.core.tween(AppMotion.STANDARD)) togetherWith fadeOut(androidx.compose.animation.core.tween(AppMotion.FAST)) }, label = "words") { _ ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                    when (val s = step) {
                        WordsStep.Start -> {
                            PageHeader(stringResource(R.string.fw_start_h1), stringResource(R.string.fw_start_lede, stringResource((vm.goal ?: Goal.unsure).shortRes)))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                WordsMode.entries.forEach { m -> OptionRow(stringResource(m.titleRes), mode == m, { vm.pickMode(m) }, hint = stringResource(m.subRes)) }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Eyebrow(stringResource(R.string.fw_tone_title))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { WordsTone.entries.forEach { tn -> Tag(stringResource(tn.titleRes), if (tone == tn) TagTone.Sage else TagTone.Neutral, onClick = { vm.pickTone(tn) }) } }
                                if (vm.goal == Goal.distance) Text(stringResource(R.string.fw_tone_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            }
                        }
                        WordsStep.Input -> {
                            PageHeader(stringResource(R.string.fw_input_h1), stringResource(R.string.fw_input_lede))
                            SurfaceCard { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (shots.isEmpty()) { Text(stringResource(R.string.fw_add_screenshot), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text); Text(stringResource(R.string.fw_screenshot_note), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted) }
                                else Text(stringResource(R.string.fw_screenshots_added, shots.size), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    TextLink(stringResource(if (shots.isEmpty()) R.string.fw_add_screenshot else R.string.fw_add_another), { if (shots.size < 5) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, small = true)
                                    if (shots.isNotEmpty()) TextLink(stringResource(R.string.common_clear), vm::removeScreenshots, small = true)
                                }
                            } }
                            PaperTextField(their, { their = it; vm.theirMessage.value = it.text }, label = stringResource(R.string.fw_their_message), placeholder = stringResource(R.string.fw_their_placeholder), minLines = 1, maxLines = 3)
                            PaperTextField(ctx, { ctx = it; vm.context.value = it.text }, label = stringResource(R.string.fw_context), placeholder = stringResource(R.string.fw_context_placeholder), minLines = 2, maxLines = 5)
                            Text(stringResource(R.string.fw_kept_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                        WordsStep.Loading -> {
                            PageHeader(stringResource(R.string.fw_loading_title), stringResource(R.string.fw_loading_sub))
                            Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(28.dp), color = c.accent, strokeWidth = 2.dp) }
                        }
                        is WordsStep.Error -> PageHeader(stringResource(if (s.unreadable) R.string.fw_error_unreadable else R.string.fw_error_network), stringResource(if (s.unreadable) R.string.fw_error_unreadable_body else R.string.fw_error_network_body))
                        is WordsStep.Result -> {
                            PageHeader(stringResource(R.string.fw_result_h1), stringResource(R.string.fw_result_sub))
                            s.replies.take(shown).forEachIndexed { i, r ->
                                SurfaceCard(kind = if (i == 0) SurfaceKind.Blush else SurfaceKind.Paper) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("“$r”", style = t.yourWords, color = c.text)
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) { TextLink(stringResource(R.string.fw_copy), { clipboard.setText(AnnotatedString(r)); vm.copied(r) }, small = true) }
                                } }
                            }
                            if (shown < s.replies.size) TextLink(stringResource(R.string.fw_see_more, s.replies.size - shown), { vm.showMore(s.replies.size) }, small = true)
                            if (outcome == WordsRequest.Outcome.Copied) SurfaceCard(kind = SurfaceKind.Sage) { Text(stringResource(R.string.fw_copied), style = t.callout, color = c.text2) }
                        }
                    }
                    DockSpacer(2)
                }
            }
        }
        BottomDock {
            when (val s = step) {
                WordsStep.Start -> AppButton(stringResource(R.string.fw_add_message), vm::toInput, state = if (mode != null) ButtonState.Default else ButtonState.Waiting)
                WordsStep.Input -> AppButton(stringResource(if (shots.isEmpty()) R.string.fw_cta_waiting else R.string.fw_cta), vm::find, state = if (shots.isNotEmpty()) ButtonState.Default else ButtonState.Waiting)
                WordsStep.Loading -> Unit
                is WordsStep.Error -> { if (!s.unreadable) AppButton(stringResource(R.string.common_try_again), vm::request); AppButton(stringResource(R.string.common_back), vm::back, variant = if (s.unreadable) ButtonVariant.Primary else ButtonVariant.Quiet) }
                is WordsStep.Result -> { AppButton(stringResource(R.string.fw_dont_reply), { vm.dontReply(s.replies.first()) }, variant = ButtonVariant.Secondary); AppButton(stringResource(R.string.fw_find_something), vm::newRequest, variant = ButtonVariant.Quiet) }
            }
        }
    }
}
