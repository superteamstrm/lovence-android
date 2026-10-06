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
        if (BuildConfig.DEBUG) intent.getStringExtra("go")?.let { go -> val nav = get<com.aleksekhhin.lovence.navigation.NavigationManager>(); when { go == "plan" -> nav.navigate(com.aleksekhhin.lovence.navigation.Route.ClarityPlan); go.startsWith("clarity:") -> go.substringAfter(":").toIntOrNull()?.let { nav.navigate(com.aleksekhhin.lovence.navigation.Route.ClarityDay(it)) } } }
        if (BuildConfig.DEBUG) intent.getStringExtra("nudge")?.let { s -> runCatching { Slot.valueOf(s) }.onSuccess { get<NudgeScheduler>().runNow(it) } }
    }
}
