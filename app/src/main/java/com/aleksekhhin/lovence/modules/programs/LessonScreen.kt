package com.aleksekhhin.lovence.modules.programs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp

/** 16 Lesson — reading screen: display lead, body 17/26, one small choice, progress in the nav, single CTA. */
@Composable
fun LessonScreen(id: String, vm: ProgramsViewModel = org.koin.androidx.compose.koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val programId = id.substringBefore(':'); val unitN = id.substringAfter(':', "2").toIntOrNull() ?: 2
    val program = com.aleksekhhin.lovence.domain.programs.ProgramCatalog.byId(programId) ?: com.aleksekhhin.lovence.domain.programs.ProgramCatalog.courses.first()
    val unit = program.units.getOrNull(unitN - 1) ?: program.units.first()
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics(onClick = vm::back), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp)) }
                Track(unitN / program.units.size.toFloat(), Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, unitN, program.units.size), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Eyebrow(listOfNotNull(unit.subtitle, unit.eyebrow, unit.minutes?.let { "$it min" }).joinToString(" · "), accent = true)
                    Text(if (unit.title.last() in ".!?…") unit.title else unit.title + ".", style = t.displayL.copy(fontSize = 21.ssp, lineHeight = 26.ssp), color = c.text)
                }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val paras = com.aleksekhhin.lovence.ui.components.paragraphs(unit.body ?: "")
                    paras.forEachIndexed { i, p ->
                        if (i == 0) Text(com.aleksekhhin.lovence.ui.components.boldMarkdown(p), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 21.ssp, fontWeight = FontWeight.Medium), color = c.text2)
                        else Text(com.aleksekhhin.lovence.ui.components.boldMarkdown(p), style = t.body.copy(lineHeight = 20.ssp), color = c.text)
                    }
                }
                DockSpacer(1)
            }
        }
        BottomDock { AppButton(stringResource(R.string.lesson_done_next), { vm.done(program.id, unitN); vm.back() }) }
    }
}
