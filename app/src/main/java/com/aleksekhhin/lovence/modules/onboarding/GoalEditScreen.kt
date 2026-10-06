package com.aleksekhhin.lovence.modules.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.domain.profile.Goal
import com.aleksekhhin.lovence.domain.profile.ProfileRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject

/** "change goal" from You / Explore: Q3 on its own (iOS GoalEdit). Saving reorders Home and shows or hides the Clarity plan. */
@Composable
fun GoalEditScreen(nav: NavigationManager = koinInject(), profile: ProfileRepository = koinInject(), analytics: AnalyticsRepository = koinInject()) {
    val c = LovenceTheme.colors
    val answers by profile.answers.collectAsStateWithLifecycle()
    var pick by rememberSaveable { mutableStateOf(answers.goal) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(R.string.ob_your_goal), NavLeading.Back, nav::goBack)
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PageHeader(stringResource(R.string.ob_goal_title), stringResource(R.string.ob_goal_edit_line))
                Goal.entries.forEach { g -> OptionRow(stringResource(g.titleRes), pick == g, { pick = g }, hint = stringResource(g.detailRes)) }
            }
        }
        BottomDock { AppButton(stringResource(R.string.common_save), { pick?.let { profile.setGoal(it); analytics.logEvent(Event.goal_changed, mapOf("goal" to it.name)) }; nav.goBack() }, state = if (pick != null) ButtonState.Default else ButtonState.Waiting) }
    }
}
