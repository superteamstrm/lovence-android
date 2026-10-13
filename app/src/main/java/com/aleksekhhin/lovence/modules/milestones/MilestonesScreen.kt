package com.aleksekhhin.lovence.modules.milestones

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

data class Milestone(val tier: Int, val badge: Int, val days: Int)

/** Name and subtitle live in `milestone_names` / `milestone_copy`, index-aligned with this list. */
val MILESTONES = listOf(
    Milestone(1, R.drawable.badge_first_step, 1),
    Milestone(2, R.drawable.badge_one_week_strong, 7),
    Milestone(3, R.drawable.badge_building_momentum, 14),
    Milestone(4, R.drawable.badge_one_month_milestone, 30),
    Milestone(5, R.drawable.badge_emotional_balance, 45),
    Milestone(6, R.drawable.badge_inner_growth, 60),
    Milestone(7, R.drawable.badge_new_chapter, 90),
    Milestone(8, R.drawable.badge_stronger_than_before, 180),
    Milestone(9, R.drawable.badge_fully_reclaimed, 365),
)

@Composable
fun milestoneName(m: Milestone): String =
    androidx.compose.ui.res.stringArrayResource(R.array.milestone_names)[m.tier - 1]

@Composable
fun milestoneCopy(m: Milestone): String =
    androidx.compose.ui.res.stringArrayResource(R.array.milestone_copy)[m.tier - 1]

/** 17 Milestones — nine rewards re-based on the cumulative count; next milestone with an honest pace estimate. Sample: 21 days. */
@Composable
fun MilestonesScreen(nav: NavigationManager = koinInject(), vm: com.aleksekhhin.lovence.modules.nocontact.NoContactViewModel = org.koin.androidx.compose.koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val nc by vm.state.collectAsStateWithLifecycle()
    val days = nc?.freeTotal ?: 0
    val next = MILESTONES.firstOrNull { it.days > days }
    val fmt = java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.getDefault())
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.milestones_title), NavLeading.Back, nav::goBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            PageHeader(stringResource(R.string.milestones_h1), androidx.compose.ui.res.pluralStringResource(R.plurals.milestones_lede, days, days))
            if (next != null) SurfaceCard(kind = SurfaceKind.Sage) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Image(painterResource(next.badge), null, Modifier.size(64.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.milestones_next, milestoneName(next)), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                        Track(days / next.days.toFloat())
                        Text(androidx.compose.ui.res.pluralStringResource(R.plurals.milestones_pace, next.days - days, days, next.days, next.days - days), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                }
            }
            SurfaceCard(padding = false) {
                MILESTONES.forEachIndexed { i, m ->
                    val earnedDay = nc?.earnedTiers?.get(m.tier)
                    val earned = earnedDay != null
                    val isNext = !earned && next == m
                    Column {
                        if (i > 0) Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
                        Row(
                            Modifier.fillMaxWidth().then(if (earned) Modifier.clickableWithHaptics { nav.navigate(Route.MilestoneReached(m.tier)) } else Modifier).padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(painterResource(m.badge), null, Modifier.size(48.dp).alpha(if (earned || isNext) 1f else 0.32f))
                            Column(Modifier.weight(1f)) {
                                Text("${milestoneName(m)} · ${androidx.compose.ui.res.pluralStringResource(R.plurals.milestone_days, m.days, m.days)}", style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = if (earned || isNext) c.text else c.textMuted)
                                Text(milestoneCopy(m), style = t.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
                            }
                            when {
                                earned -> Text(java.time.LocalDate.ofEpochDay(earnedDay!!).format(fmt), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                                isNext -> Tag(stringResource(R.string.nocontact_to_go, m.days - days), TagTone.Blush)
                            }
                        }
                    }
                }
            }
            Tail(stringResource(R.string.milestones_tail))
            Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
        }
    }
}
