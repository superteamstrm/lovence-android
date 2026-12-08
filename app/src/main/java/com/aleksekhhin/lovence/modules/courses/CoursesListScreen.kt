package com.aleksekhhin.lovence.modules.courses

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Every course in one list (iOS RDCoursesListView): cover, title, caption, and either progress or a Finished tag. */
@Composable
fun CoursesListScreen(kind: String, vm: CoursesListViewModel = koinViewModel { parametersOf(kind) }) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val rows by vm.rows.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refresh() }
    val title = when (vm.kind) {
        CoursesKind.Taken -> R.string.profile_courses_taken
        CoursesKind.Saved -> R.string.profile_saved
        CoursesKind.All -> R.string.profile_courses
    }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(title), NavLeading.Back, vm::back)
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
            ) {
                val list = rows ?: return@Column
                if (list.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Image(painterResource(R.drawable.empty_programs), null, Modifier.size(114.dp))
                        Text(
                            stringResource(if (vm.kind == CoursesKind.Saved) R.string.cl_saved_empty_h else R.string.cl_taken_empty_h),
                            style = t.displayM, color = c.text, textAlign = TextAlign.Center,
                        )
                        Text(
                            stringResource(if (vm.kind == CoursesKind.Saved) R.string.cl_saved_empty_line else R.string.cl_taken_empty_line),
                            style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center,
                        )
                        AppButton(stringResource(R.string.cl_browse), vm::browse, variant = ButtonVariant.Quiet, modifier = Modifier.padding(top = 8.dp))
                    }
                } else {
                    when (vm.kind) {
                        CoursesKind.Taken -> R.string.cl_taken_line
                        CoursesKind.Saved -> R.string.cl_saved_line
                        CoursesKind.All -> null
                    }?.let { Text(stringResource(it), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { list.forEach { CourseListRow(it, vm::open) } }
                }
                Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
            }
        }
    }
}

@Composable
private fun CourseListRow(row: CourseRow, onOpen: (String) -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    SurfaceCard(kind = SurfaceKind.Paper, padding = false) {
        Row(
            Modifier.fillMaxWidth().clickableWithHaptics { onOpen(row.program.id) }.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            row.program.cover?.let { Image(painterResource(it), null, Modifier.size(72.dp).clip(AppShapes.md), contentScale = ContentScale.Crop) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(row.program.name, style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                Text(row.program.caption, style = t.footnote, color = c.textMuted)
                when {
                    row.isFinished -> Tag(stringResource(R.string.cl_finished), TagTone.Sage)
                    row.done > 0 -> {
                        Track(row.done.toFloat() / row.total.coerceAtLeast(1), Modifier.widthIn(max = 140.dp).padding(top = 2.dp))
                        Text(stringResource(R.string.programs_steps_done, row.done, row.total), style = t.caption, color = c.textMuted)
                    }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
