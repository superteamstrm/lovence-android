package com.aleksekhhin.lovence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aleksekhhin.lovence.domain.notifications.Slot
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelPayload
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.aleksekhhin.lovence.navigation.AppNavHost
import com.aleksekhhin.lovence.service.notifications.NudgeScheduler
import org.koin.android.ext.android.get
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/**
 * Content only; the system splash covers the first frame (themes.xml) and hands over to
 * [com.aleksekhhin.lovence.modules.splash.SplashScreen], which is the designed one.
 *
 * The handover is a cross-fade rather than a cut: the two draw the same icon on the same
 * background but at different sizes and heights, so swapping them in one frame reads as a jolt.
 * Our screen animates the icon down into place; this fades the system one out over it.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setOnExitAnimationListener { provider ->
            provider.view.animate().alpha(0f).setDuration(SPLASH_FADE_MS)
                .withEndAction { provider.remove() }.start()
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LovenceTheme { AppNavHost() } }
        // web2app safety net. Unified Deep Linking normally delivers the FunnelFox identity first
        // and the repository ignores this repeat; the point is the case where it does not — the
        // parameters are still sitting on the `lovence://` URI the OneLink falls back to
        // (`af_dp`), and reading them is the difference between a paying buyer and a paywall.
        // iOS reads the opened URL the same way.
        //
        // Only on a fresh start, never on a recreation: the Activity keeps the intent it was
        // opened with, so a theme, font-size or locale change would replay the same link — and a
        // replayed `uri` link reads as the person tapping it again, which undoes Delete Account
        // (reproduced on the emulator with `cmd uimode night yes`, 2026-12-08).
        if (savedInstanceState == null) intent?.data?.let { uri ->
            val params = runCatching { uri.queryParameterNames.associateWith { uri.getQueryParameter(it) } }.getOrNull()
            if (!params.isNullOrEmpty() &&
                (WebFunnelPayload.isWebFunnelClick(params) || WebFunnelPayload.from(params) != null)
            ) {
                get<WebFunnelRepository>().link(params, source = "uri")
            }
        }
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
        // Debug only: stands in for the FunnelFox OneLink, which an emulator never receives and
        // which cannot be replayed on a device without reinstalling. Same payload the real link
        // carries, so it exercises the same parser and the same identify:
        //   am start … --es ff '{"user_id":"ff-test-1","email":"qa@example.com"}'
        // (iOS does this with the WEB_FUNNEL_DEBUG_PAYLOAD scheme variable.)
        if (BuildConfig.DEBUG && savedInstanceState == null) intent.getStringExtra("ff")?.let { raw ->
            get<com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository>()
                .link(mapOf("pid" to "fnlfx", "deep_link_value" to raw), source = "debug")
        }
    }

    private companion object { const val SPLASH_FADE_MS = 260L }
}
