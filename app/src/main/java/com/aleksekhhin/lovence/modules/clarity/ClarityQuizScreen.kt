package com.aleksekhhin.lovence.modules.clarity

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject

data class ClarityQ(val title: String, val sub: String? = null, val options: List<String> = emptyList(), val multi: Boolean = false, val none: Int? = null, val free: Boolean = false)

val CLARITY_QUESTIONS = listOf(
    ClarityQ("How long ago did you break up?", options = listOf("Less than a week ago", "1–4 weeks ago", "1–3 months ago", "More than 3 months ago")),
    ClarityQ("Who ended it?", options = listOf("They did", "I did", "We decided together", "It’s complicated")),
    ClarityQ("What was the main reason?", "The one that comes first.", listOf("We were overwhelmed by our problems", "One of us stopped feeling close", "Trust was broken", "We wanted different things", "It ended in the heat of the moment", "I’m not sure anymore", "Something else")),
    ClarityQ("What changed for you since?", "Pick everything true.", listOf("I realised I still want the relationship", "I miss them but I’m unsure about going back", "I see our problems differently now", "I feel guilty", "I mostly feel lonely", "I question whether it was the right choice"), multi = true),
    ClarityQ("What has happened since the breakup?", options = listOf("I texted or called them repeatedly", "I asked for another chance", "We got back together and broke up again", "We met or slept together", "They reached out first", "We’ve had calm conversations", "We’ve both kept some distance", "Nothing — we haven’t been in touch"), multi = true, none = 7),
    ClarityQ("How do they respond to you now?", options = listOf("Warm and genuinely interested", "Normally — sometimes they initiate", "They respond, but I’m the one reaching out", "Cold or distant", "They ignore me", "They’ve asked me to leave them alone", "They’ve stopped replying", "I’ve chosen not to be in touch")),
    ClarityQ("What are you hoping for right now?", options = listOf("The relationship back", "One calm conversation", "To apologise", "To know whether there’s still a chance", "Closure", "To stop thinking about them")),
    ClarityQ("If they said they don’t want to get back together — could you accept it?", "Honest answer. It changes what we suggest.", listOf("Yes, even though it would hurt", "I think so, but it would be hard", "I’m not sure", "No, I’d keep trying")),
    ClarityQ("What would need to change for it to be healthy?", "In your words.", free = true),
)

/** PRD routing: Q6 "asked me to leave them alone" → boundary; Q6 cold/ignore/stopped or Q8 "keep trying" → notyet; else possible. */
fun clarityResult(answers: List<Set<Int>>): String = when {
    5 in answers[5] -> "boundary"
    answers[5].any { it in listOf(3, 4, 6) } || 3 in answers[7] -> "notyet"
    else -> "possible"
}

/** 30 Clarity quiz — nine questions, pinned CTA, focus moves to each new question. Answers live for the session only. */
@Composable
fun ClarityQuizScreen(nav: NavigationManager = koinInject(), session: com.aleksekhhin.lovence.domain.clarity.ClaritySession = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var i by rememberSaveable { mutableIntStateOf(0) }
    val answers = rememberSaveable { mutableStateOf(List(9) { setOf<Int>() }) }
    var free by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val q = CLARITY_QUESTIONS[i]
    val can = q.free || answers.value[i].isNotEmpty()
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).then(if (i > 0) Modifier.clickableWithHaptics { i-- } else Modifier), contentAlignment = Alignment.Center) {
                    if (i > 0) Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp))
                }
                Track((i + 1) / 9f, Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, i + 1, 9), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            AnimatedContent(i, transitionSpec = {
                if (targetState > initialState) slideInHorizontally(AppMotion.standard()) { it / 4 } + fadeIn(AppMotion.standard()) togetherWith slideOutHorizontally(AppMotion.standard()) { -it / 4 } + fadeOut(AppMotion.standard())
                else slideInHorizontally(AppMotion.standard()) { -it / 4 } + fadeIn(AppMotion.standard()) togetherWith slideOutHorizontally(AppMotion.standard()) { it / 4 } + fadeOut(AppMotion.standard())
            }, label = "quiz") { k ->
                val qq = CLARITY_QUESTIONS[k]
                Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Eyebrow(stringResource(R.string.cq_eyebrow), accent = true)
                        PageHeader(qq.title, qq.sub)
                    }
                    if (qq.free) {
                        PaperTextField(free, { free = it }, label = qq.title, placeholder = stringResource(R.string.cq_free_placeholder), minLines = 4, maxLines = 7)
                        Text(stringResource(R.string.cq_free_hint), style = t.footnote, color = c.textMuted)
                    } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        qq.options.forEachIndexed { o, label ->
                            val sel = o in answers.value[k]
                            OptionRow(label, sel, {
                                val cur = answers.value[k]
                                val next = when {
                                    !qq.multi -> setOf(o)
                                    qq.none == o -> if (sel) emptySet() else setOf(o)
                                    sel -> cur - o
                                    else -> (cur - setOfNotNull(qq.none)) + o
                                }
                                answers.value = answers.value.toMutableList().also { it[k] = next }
                            }, Modifier.padding(top = if (qq.none == o) 8.dp else 0.dp), multi = qq.multi)
                        }
                    }
                    DockSpacer(1)
                }
            }
        }
        BottomDock {
            AppButton(stringResource(if (i == 8) R.string.cq_see_result else R.string.common_continue), { if (i < 8) i++ else { session.set(answers.value); nav.navigate(Route.ClarityResult(clarityResult(answers.value))) } }, state = if (can) ButtonState.Default else ButtonState.Waiting)
        }
    }
}
