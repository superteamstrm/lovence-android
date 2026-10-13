package com.aleksekhhin.lovence.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.modules.breathe.BreatheScreen
import com.aleksekhhin.lovence.modules.clarity.ClarityDayScreen
import com.aleksekhhin.lovence.modules.clarity.ClarityPlanScreen
import com.aleksekhhin.lovence.modules.clarity.ClarityQuizScreen
import com.aleksekhhin.lovence.modules.clarity.ClarityResultScreen
import com.aleksekhhin.lovence.modules.clarity.ClaritySafetyScreen
import com.aleksekhhin.lovence.modules.journal.JournalEntryScreen
import com.aleksekhhin.lovence.modules.journal.PatternsScreen
import com.aleksekhhin.lovence.modules.journal.ThoughtJournalScreen
import com.aleksekhhin.lovence.modules.milestones.MilestoneReachedScreen
import com.aleksekhhin.lovence.modules.milestones.MilestonesScreen
import com.aleksekhhin.lovence.modules.nocontact.NoContactScreen
import com.aleksekhhin.lovence.modules.nocontact.NoContactSetupScreen
import com.aleksekhhin.lovence.modules.programs.CourseScreen
import com.aleksekhhin.lovence.modules.programs.LessonScreen
import com.aleksekhhin.lovence.modules.programs.ProgramDayScreen
import com.aleksekhhin.lovence.modules.programs.ProgramsScreen
import com.aleksekhhin.lovence.modules.roadmap.RoadmapScreen
import com.aleksekhhin.lovence.modules.safety.SafetyScreen
import com.aleksekhhin.lovence.modules.settings.MyDataScreen
import com.aleksekhhin.lovence.modules.settings.NotificationsScreen
import com.aleksekhhin.lovence.modules.shell.ShellScreen
import com.aleksekhhin.lovence.modules.sos.sosGraph
import com.aleksekhhin.lovence.modules.stub.StubScreen
import com.aleksekhhin.lovence.modules.welcome.WelcomeScreen
import org.koin.compose.koinInject

@Composable
fun AppNavHost(navigationManager: NavigationManager = koinInject(), prefs: PreferencesRepository = koinInject()) {
    val nav = rememberNavController()
    LaunchedEffect(Unit) {
        navigationManager.commands.collect { cmd ->
            when (cmd) {
                is NavigationCommand.Navigate -> nav.navigate(cmd.route)
                NavigationCommand.Back -> if (nav.previousBackStackEntry != null) nav.popBackStack()   // never pop the last entry into a blank host
                NavigationCommand.PopToShell -> nav.navigate(Route.Shell) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
                NavigationCommand.RestartSos -> nav.navigate(Route.Sos) { popUpTo<Route.Sos> { inclusive = true }; launchSingleTop = true }
            }
        }
    }
    val profile: com.aleksekhhin.lovence.domain.profile.ProfileRepository = org.koin.compose.koinInject()
    val start: Route = when {
        !prefs.hasSeenWelcome() -> Route.Welcome
        !profile.answers.value.isComplete -> Route.Onboarding   // native by default; the screen swaps to the Adapty onboarding if its remote config says so
        !prefs.hasFinishedOnboarding() -> Route.Flow(com.aleksekhhin.lovence.domain.adapty.Placement.Onboarding.name, afterOnboarding = true)
        else -> Route.Shell
    }
    NavHost(
        nav, startDestination = start,
        enterTransition = enterSlide, exitTransition = exitSlide, popEnterTransition = popEnterSlide, popExitTransition = popExitSlide,
    ) {
        composable<Route.Welcome> { WelcomeScreen() }
        composable<Route.SignIn> { com.aleksekhhin.lovence.modules.signin.SignInScreen() }
        composable<Route.Onboarding>(enterTransition = fadeEnter, exitTransition = fadeExit, popEnterTransition = fadeEnter, popExitTransition = fadeExit) { com.aleksekhhin.lovence.modules.onboarding.OnboardingScreen() }
        composable<Route.Portrait> { com.aleksekhhin.lovence.modules.portrait.PortraitScreen() }
        composable<Route.LovePalm> { com.aleksekhhin.lovence.modules.palm.LovePalmScreen() }
        composable<Route.FindWords> { com.aleksekhhin.lovence.modules.findwords.FindWordsScreen() }
        composable<Route.FindWordsHistory> { com.aleksekhhin.lovence.modules.findwords.FindWordsHistoryScreen() }
        composable<Route.GoalEdit> { com.aleksekhhin.lovence.modules.onboarding.GoalEditScreen() }
        composable<Route.Flow>(enterTransition = fadeEnter, exitTransition = fadeExit, popEnterTransition = fadeEnter, popExitTransition = fadeExit) { entry ->
            val route = entry.toRoute<Route.Flow>()
            com.aleksekhhin.lovence.modules.flow.FlowScreen(com.aleksekhhin.lovence.domain.adapty.Placement.entries.firstOrNull { it.name == route.placement } ?: com.aleksekhhin.lovence.domain.adapty.Placement.Main, route.afterOnboarding)
        }
        composable<Route.Shell>(enterTransition = fadeEnter, exitTransition = fadeExit, popEnterTransition = fadeEnter, popExitTransition = fadeExit) { ShellScreen() }
        composable<Route.Safety>(enterTransition = enterUp, popExitTransition = exitDown) { SafetyScreen() }
        sosGraph(nav)
        // UI-first batches replace these stubs one by one.
        composable<Route.NoContact> { NoContactScreen() }
        composable<Route.NoContactSetup> { NoContactSetupScreen() }
        composable<Route.Breathe>(enterTransition = enterUp, popExitTransition = exitDown) { BreatheScreen() }
        composable<Route.Roadmap> { RoadmapScreen() }
        composable<Route.Milestones> { MilestonesScreen() }
        composable<Route.MilestoneReached> { e -> MilestoneReachedScreen(e.toRoute<Route.MilestoneReached>().tier) }
        composable<Route.Programs> { ProgramsScreen() }
        composable<Route.ProgramDay> { e -> ProgramDayScreen(e.toRoute<Route.ProgramDay>().id) }
        composable<Route.Course> { e -> CourseScreen(e.toRoute<Route.Course>().id) }
        composable<Route.CoursesList> { e -> com.aleksekhhin.lovence.modules.courses.CoursesListScreen(e.toRoute<Route.CoursesList>().kind) }
        composable<Route.Lesson> { e -> LessonScreen(e.toRoute<Route.Lesson>().id) }
        composable<Route.ThoughtJournal> { ThoughtJournalScreen() }
        composable<Route.JournalEntry>(enterTransition = enterUp, popExitTransition = exitDown) { JournalEntryScreen() }
        composable<Route.Patterns> { PatternsScreen() }
        composable<Route.Notifications> { NotificationsScreen() }
        composable<Route.MyData> { MyDataScreen() }
        composable<Route.ClaritySafety> { ClaritySafetyScreen() }
        composable<Route.ClarityQuiz> { ClarityQuizScreen() }
        composable<Route.ClarityResult> { e -> ClarityResultScreen(e.toRoute<Route.ClarityResult>().kind) }
        composable<Route.ClarityPlan> { ClarityPlanScreen() }
        composable<Route.ClarityDay> { e -> val d = e.toRoute<Route.ClarityDay>().day; if (com.aleksekhhin.lovence.domain.clarity.ClarityContent.day(d)?.isHandBuilt != false) ClarityDayScreen(d) else com.aleksekhhin.lovence.modules.clarity.ClarityDayFlowScreen(d) }
        composable<Route.ComingLater> { e -> StubScreen(when (e.toRoute<Route.ComingLater>().titleKey) { "portrait" -> R.string.later_portrait; "palm" -> R.string.later_palm; else -> R.string.later_findwords }) }
    }
}
