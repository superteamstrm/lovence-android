package com.aleksekhhin.lovence.modules.clarity

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AnswerLine(val warn: Boolean, val question: String, val answer: String, val note: String? = null)

/** `.answers` line: ✓ in favour (sage) or ! caution (clay), same circle weight; question · "answer" · note. */
@Composable
fun AnswerLineView(a: AnswerLine) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.padding(top = 23.dp).size(17.dp).border(1.5.dp, if (a.warn) c.accentText else c.sageText, CircleShape), contentAlignment = Alignment.Center) {
            Text(if (a.warn) "!" else "✓", style = t.caption.copy(fontWeight = FontWeight.Bold), color = if (a.warn) c.accentText else c.sageText)
        }
        Column {
            Text(a.question, style = t.footnote, color = c.textMuted)
            Text("“${a.answer}”", style = t.yourWords, color = c.text, modifier = Modifier.padding(top = 2.dp))
            if (a.note != null) Text(a.note, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** 31 / 32 / 32.2 Clarity result — a journal entry: date, what you told us, the verdict, the next step. */
@Composable
fun ClarityResultScreen(kind: String, nav: NavigationManager = koinInject(), session: com.aleksekhhin.lovence.domain.clarity.ClaritySession = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val ans = session.answers.value
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val dateline = stringResource(if (hour >= 18 || hour < 5) R.string.common_tonight else R.string.common_today) + " · " + SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(Date())
    val cardKind = if (kind == "possible") SurfaceKind.Sage else SurfaceKind.Blush
    val respondOptions = androidx.compose.ui.res.stringArrayResource(R.array.cq_q6_options)
    val acceptOptions = androidx.compose.ui.res.stringArrayResource(R.array.cq_q8_options)
    val reasonOptions = androidx.compose.ui.res.stringArrayResource(R.array.cq_q3_options)
    val qRespond = stringResource(R.string.cr_line_respond)
    val qAcceptNo = stringResource(R.string.cr_line_accept_no)
    val lines = if (ans != null) linesFromAnswers(kind, ans) else when (kind) {   // opened without a quiz: example answers, as in the gallery
        "notyet" -> listOf(
            AnswerLine(true, qRespond, respondOptions[3], stringResource(R.string.cr_note_reaching_out)),
            AnswerLine(true, qAcceptNo, acceptOptions[3], stringResource(R.string.cr_note_loop)),
        )
        "boundary" -> listOf(AnswerLine(true, qRespond, respondOptions[5], stringResource(R.string.cr_note_respect)))
        else -> listOf(
            AnswerLine(false, qRespond, respondOptions[1]),
            AnswerLine(false, qAcceptNo, acceptOptions[0]),
            AnswerLine(true, stringResource(R.string.cr_line_reason), reasonOptions[2], stringResource(R.string.cr_note_four_days)),
        )
    }
    val (title, lede) = when (kind) {
        "notyet" -> R.string.cr_notyet_h to R.string.cr_notyet_lede
        "boundary" -> R.string.cr_boundary_h to R.string.cr_boundary_lede
        else -> R.string.cr_possible_h to R.string.cr_possible_lede
    }
    val focus = when (kind) { "notyet" -> R.string.cr_notyet_focus; "boundary" -> R.string.cr_boundary_focus; else -> R.string.cr_possible_focus }
    val comfort = when (kind) { "notyet" -> R.string.cr_notyet_comfort; "boundary" -> R.string.cr_boundary_comfort; else -> null }
    val sticker = if (kind == "possible") R.drawable.sticker_prog_clarity_plan else R.drawable.sticker_no_contact
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar("", NavLeading.None) { TextLink(stringResource(R.string.common_close), nav::popToShell, small = true) }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(dateline, style = t.yourWords.copy(fontSize = 11.ssp, lineHeight = 15.ssp), color = c.textMuted)
                SurfaceCard(kind = cardKind) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.cr_what_you_told), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                        lines.forEach { AnswerLineView(it) }
                    }
                }
                if (comfort != null) Text(stringResource(comfort), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(title), style = t.displayL, color = c.text)
                    Text(stringResource(lede), style = t.callout, color = c.text2)
                }
                Row(Modifier.fillMaxWidth().background(c.surface, AppShapes.lg).border(1.dp, c.divider, AppShapes.lg).padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(painterResource(sticker), null, Modifier.size(40.dp))
                    Column {
                        Text(stringResource(R.string.cr_your_focus), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
                        Text(stringResource(focus), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Text(stringResource(if (kind == "possible") R.string.cr_scope_possible else R.string.cr_scope_other), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                DockSpacer(2)
            }
        }
        BottomDock {
            if (kind == "possible") {
                AppButton(stringResource(R.string.cr_build_plan), { nav.navigate(Route.ClarityPlan) })
                AppButton(stringResource(R.string.cr_sit_with_this), nav::popToShell, variant = ButtonVariant.Quiet)
            } else {
                AppButton(stringResource(R.string.cr_start_nocontact), { nav.navigate(Route.NoContact) })
                AppButton(stringResource(R.string.cr_text_anyway), nav::restartSos, variant = ButtonVariant.Quiet)
            }
        }
    }
}

/** PRD §4: "What you told us" is built only from the answers that chose the result. Never quote an answer the user did not give. */
@Composable
fun linesFromAnswers(kind: String, ans: List<Set<Int>>): List<AnswerLine> {
    val q = CLARITY_QUESTIONS
    @Composable fun one(i: Int) = ans[i].firstOrNull()?.let { androidx.compose.ui.res.stringArrayResource(q[i].options!!)[it] }
    val respond = one(5); val acceptNo = one(7); val reason = one(2)
    val qRespond = stringResource(R.string.cr_line_respond)
    val qAcceptNo = stringResource(R.string.cr_line_accept_no)
    val qReason = stringResource(R.string.cr_line_reason)
    return when (kind) {
        "boundary" -> listOfNotNull(respond?.let { AnswerLine(true, qRespond, it, stringResource(R.string.cr_note_respect)) })
        "notyet" -> listOfNotNull(
            respond?.takeIf { ans[5].any { k -> k in listOf(3, 4, 6) } }?.let { AnswerLine(true, qRespond, it, stringResource(R.string.cr_note_reaching_out)) },
            acceptNo?.takeIf { 3 in ans[7] }?.let { AnswerLine(true, qAcceptNo, it, stringResource(R.string.cr_note_loop)) },
        )
        else -> listOfNotNull(
            respond?.let { AnswerLine(false, qRespond, it) },
            acceptNo?.let { AnswerLine(false, qAcceptNo, it) },
            reason?.takeIf { 2 in ans[2] }?.let { AnswerLine(true, qReason, it, stringResource(R.string.cr_note_four_days)) },
        )
    }
}
