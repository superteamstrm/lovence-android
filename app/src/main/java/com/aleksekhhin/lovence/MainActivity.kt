package com.aleksekhhin.lovence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aleksekhhin.lovence.domain.notifications.Slot
import com.aleksekhhin.lovence.navigation.AppNavHost
import com.aleksekhhin.lovence.service.notifications.NudgeScheduler
import org.koin.android.ext.android.get
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** Content only; the system splash covers the first frame (themes.xml). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LovenceTheme { AppNavHost() } }
        // Debug only: `am start … --es go clarity:5` / `--es go plan` jumps straight to a screen for device checks.
        if (BuildConfig.DEBUG) intent.getStringExtra("go")?.let { go ->
            val nav = get<com.aleksekhhin.lovence.navigation.NavigationManager>()
            val target: com.aleksekhhin.lovence.navigation.Route? = when (go) {
                "plan" -> com.aleksekhhin.lovence.navigation.Route.ClarityPlan; "palm" -> com.aleksekhhin.lovence.navigation.Route.LovePalm; "portrait" -> com.aleksekhhin.lovence.navigation.Route.Portrait; "words" -> com.aleksekhhin.lovence.navigation.Route.FindWords; "wordshistory" -> com.aleksekhhin.lovence.navigation.Route.FindWordsHistory
                "nocontact" -> com.aleksekhhin.lovence.navigation.Route.NoContact; "ncsetup" -> com.aleksekhhin.lovence.navigation.Route.NoContactSetup; "breathe" -> com.aleksekhhin.lovence.navigation.Route.Breathe; "roadmap" -> com.aleksekhhin.lovence.navigation.Route.Roadmap; "milestones" -> com.aleksekhhin.lovence.navigation.Route.Milestones
                "programs" -> com.aleksekhhin.lovence.navigation.Route.Programs; "journal" -> com.aleksekhhin.lovence.navigation.Route.ThoughtJournal; "entry" -> com.aleksekhhin.lovence.navigation.Route.JournalEntry; "patterns" -> com.aleksekhhin.lovence.navigation.Route.Patterns; "notifications" -> com.aleksekhhin.lovence.navigation.Route.Notifications
                "mydata" -> com.aleksekhhin.lovence.navigation.Route.MyData; "safety" -> com.aleksekhhin.lovence.navigation.Route.Safety; "sos" -> com.aleksekhhin.lovence.navigation.Route.Sos; "onboarding" -> com.aleksekhhin.lovence.navigation.Route.Onboarding; "goal" -> com.aleksekhhin.lovence.navigation.Route.GoalEdit; "gate" -> com.aleksekhhin.lovence.navigation.Route.ClaritySafety; "quiz" -> com.aleksekhhin.lovence.navigation.Route.ClarityQuiz
                "milestone" -> com.aleksekhhin.lovence.navigation.Route.MilestoneReached(2)
                else -> if (go.startsWith("clarity:")) go.substringAfter(":").toIntOrNull()?.let { com.aleksekhhin.lovence.navigation.Route.ClarityDay(it) } else null
            }
            target?.let { nav.navigate(it) }
        }
        if (BuildConfig.DEBUG) intent.getStringExtra("nudge")?.let { s -> runCatching { Slot.valueOf(s) }.onSuccess { get<NudgeScheduler>().runNow(it) } }
    }
}
