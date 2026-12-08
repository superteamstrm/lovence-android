package com.aleksekhhin.lovence.modules.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolunteerActivism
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
import com.aleksekhhin.lovence.ui.components.AppSwitch
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SettingsRow
import com.aleksekhhin.lovence.ui.components.StageStrip
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 03 You (Profile): stage + goal, weekly patterns, milestones, courses, account. Sample data. */
@Composable
fun ProfileScreen(nav: NavigationManager = koinInject(), tabs: com.aleksekhhin.lovence.modules.shell.TabsViewModel = org.koin.androidx.compose.koinViewModel(), programsVm: com.aleksekhhin.lovence.modules.programs.ProgramsViewModel = org.koin.androidx.compose.koinViewModel(), prefs: com.aleksekhhin.lovence.data.PreferencesRepository = koinInject(), subscription: com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository = koinInject(), profile: com.aleksekhhin.lovence.domain.profile.ProfileRepository = koinInject()) {
    val answers by profile.answers.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val nc by tabs.noContact.collectAsStateWithLifecycle()
    val week by tabs.week.collectAsStateWithLifecycle()
    val programs by programsVm.progress.collectAsStateWithLifecycle()
    val sub by subscription.state.collectAsStateWithLifecycle()
    val cfg by subscription.config.collectAsStateWithLifecycle()
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val webFunnel = koinInject<com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository>()
    val analytics = koinInject<com.aleksekhhin.lovence.data.AnalyticsRepository>()
    val isWebUser by webFunnel.isWebUser.collectAsStateWithLifecycle()
    /**
     * The cancellation funnel's address, or null while it is unknown or there is nothing to open.
     * Built off the main thread because `fpid` is read from the Adapty profile; a null simply
     * hides the row, which is also what a blank `ff_cancel_link` does.
     */
    val cancelUrl by androidx.compose.runtime.produceState<String?>(null, isWebUser, cfg.ff) {
        value = if (isWebUser) webFunnel.cancellationUrl(cfg.ff.cancelLink, cfg.ff.fpidAttribute) else null
    }
    /** Web buyers write to their own mailbox when the config names one. */
    val supportEmail = cfg.ff.supportEmail.takeIf { isWebUser && cfg.ff.showSupport && it.isNotBlank() }
        ?: com.aleksekhhin.lovence.domain.links.Links.SUPPORT_EMAIL
    /** A web buyer is entitled by the link alone, exactly as in `PaywallGate`. */
    val entitled = sub.isSubscribed || isWebUser
    val coursesTaken = programs?.count { it.program.kind == com.aleksekhhin.lovence.domain.programs.ProgramKind.Course && it.doneCount > 0 } ?: 0
    val savedCourses = org.koin.compose.koinInject<com.aleksekhhin.lovence.data.PreferencesRepository>().savedCourses().size
    val anyNudge = listOf("task", "checkin", "milestones", "coach").any { prefs.notificationFlag(it, true) }
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
        Spacer(Modifier.height(0.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.profile_title), style = t.displayM, color = c.text)
            Text(stringResource(R.string.profile_since, "Sofia", "2 Sep"), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
        }
        SurfaceCard(kind = SurfaceKind.Sage) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.home_stage, stringResource(answers.stage.nameRes)), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                    TextLink(stringResource(R.string.tool_roadmap), { nav.navigate(Route.Roadmap) }, small = true)
                }
                StageStrip(current = answers.stage.ordinal)
                Text(stringResource(answers.stage.lineRes), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(stringResource(R.string.profile_goal, stringResource((answers.goal ?: com.aleksekhhin.lovence.domain.profile.Goal.unsure).shortRes)), TagTone.Blush)
                    TextLink(stringResource(R.string.profile_change_goal), { nav.navigate(Route.GoalEdit) }, small = true)
                }
            }
        }
        Column {
            SectionHeader(stringResource(R.string.profile_patterns), stringResource(R.string.profile_full_report), { nav.navigate(Route.Patterns) })
            SurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val checked = week.count { it != null }
                    Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                        week.forEach { ci ->
                            val lvl = ci?.let { com.aleksekhhin.lovence.domain.checkin.moodLevel(it.mood) }
                            val h = if (lvl == null) 0.08f else 0.25f + lvl * 0.17f
                            Box(Modifier.weight(1f).fillMaxHeight(h).background(when { lvl == null -> c.surface2; lvl >= 4 -> c.accent; lvl >= 3 -> c.accentWarm; else -> c.tintStrong }, RoundedCornerShape(4.dp)))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val today = java.time.LocalDate.now()
                        (6 downTo 0).forEach { d -> Text(today.minusDays(d.toLong()).dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault()), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted) }
                    }
                    Text(if (checked == 0) stringResource(R.string.profile_patterns_none) else androidx.compose.ui.res.pluralStringResource(R.plurals.profile_patterns_checked, checked, checked), style = t.yourWords, color = c.text)
                }
            }
        }
        Column {
            SectionHeader(stringResource(R.string.milestones_title), stringResource(R.string.tool_no_contact), { nav.navigate(Route.NoContact) })
            SurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.profile_days_of_30, nc?.freeLast30 ?: 0), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f))
                        if (nc?.nextMilestone != null) Text(stringResource(R.string.profile_to_next, nc!!.toNext), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(R.drawable.badge_first_step to "1 day", R.drawable.badge_one_week_strong to "7 days", R.drawable.badge_building_momentum to "14 days", R.drawable.badge_one_month_milestone to "30 days").forEachIndexed { i, (res, l) ->
                            val earned = (i + 1) in (nc?.earnedTiers ?: emptyMap())
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Image(painterResource(res), null, Modifier.size(44.dp).alpha(if (earned) 1f else 0.32f))
                                Text(l, style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            }
                        }
                    }
                }
            }
        }
        Column {
            SectionHeader(stringResource(R.string.profile_courses))
            SurfaceCard(padding = false) {
                SettingsRow(stringResource(R.string.profile_courses_taken), Icons.Default.CheckCircleOutline, { nav.navigate(Route.CoursesList(com.aleksekhhin.lovence.modules.courses.CoursesKind.Taken.name)) }, value = coursesTaken.toString(), first = true)
                SettingsRow(stringResource(R.string.profile_saved), Icons.Default.BookmarkBorder, { nav.navigate(Route.CoursesList(com.aleksekhhin.lovence.modules.courses.CoursesKind.Saved.name)) }, value = savedCourses.toString())
            }
        }
        Column {
            SectionHeader(stringResource(R.string.profile_account))
            SurfaceCard(padding = false) {
                // Material Symbols shaped after the Figma rows (sparkles, bell, lock-in-shield,
                // heart, question mark). The Figma masters are outlined SF Symbols — Apple's, and
                // licensed for Apple platforms only, so they must not ship in the APK.
                // Hidden for the review audience: the row is a door to the paywall, and `free_access`
                // means no paywall is shown anywhere. A subscriber still sees it, to read "active".
                if (entitled || !cfg.freeAccess) SettingsRow(stringResource(R.string.profile_plus), Icons.Outlined.AutoAwesome, { if (!entitled) nav.navigate(Route.Flow(com.aleksekhhin.lovence.domain.adapty.Placement.Main.name)) }, subtitle = stringResource(if (isWebUser) R.string.profile_plus_active_web else if (entitled) R.string.profile_plus_active else R.string.profile_plus_inactive), first = true)
                // web2app only: the plan was bought on the website, so Google Play has nothing to
                // cancel — the FunnelFox cancellation funnel does, and it recognises the buyer by
                // the `fpid` this URL carries.
                if (cancelUrl != null && cfg.ff.showManageSubscription) {
                    SettingsRow(stringResource(R.string.profile_manage_subscription), Icons.Outlined.OpenInNew, {
                        analytics.logEvent(com.aleksekhhin.lovence.data.Event.web_funnel_cancel_opened)
                        com.aleksekhhin.lovence.domain.links.Links.open(ctx, cancelUrl!!)
                    })
                }
                SettingsRow(stringResource(R.string.notifications_title), Icons.Outlined.NotificationsNone, { nav.navigate(Route.Notifications) }, subtitle = stringResource(R.string.profile_notifications_sub), chevron = false, trailing = { AppSwitch(anyNudge, null) })
                SettingsRow(stringResource(R.string.mydata_title), Icons.Outlined.Security, { nav.navigate(Route.MyData) }, subtitle = stringResource(R.string.profile_mydata_sub))
                SettingsRow(stringResource(R.string.profile_safety), Icons.Outlined.VolunteerActivism, { nav.navigate(Route.Safety) }, subtitle = stringResource(R.string.profile_safety_sub))
                SettingsRow(stringResource(R.string.profile_support), Icons.AutoMirrored.Outlined.HelpOutline, { com.aleksekhhin.lovence.domain.links.Links.openSupportMail(ctx, supportEmail) }, subtitle = supportEmail)
                SettingsRow(stringResource(R.string.settings_title), Icons.Outlined.Settings, { nav.navigate(Route.Settings) })
            }
        }
        // No legal links here any more: they live in Settings → Legal, and Figma's tail carries
        // only this line (plus Sign out, which waits on the account work).
        Tail(stringResource(R.string.profile_tail))
        Spacer(Modifier.height(AppSpacing.lg))
    }
}
