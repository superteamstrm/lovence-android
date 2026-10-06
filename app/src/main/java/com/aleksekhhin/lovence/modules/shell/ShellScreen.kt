package com.aleksekhhin.lovence.modules.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aleksekhhin.lovence.modules.explore.ExploreScreen
import com.aleksekhhin.lovence.modules.home.HomeScreen
import com.aleksekhhin.lovence.modules.profile.ProfileScreen
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.ShellRoute
import com.aleksekhhin.lovence.navigation.fadeEnter
import com.aleksekhhin.lovence.navigation.fadeExit
import com.aleksekhhin.lovence.ui.components.Tab
import com.aleksekhhin.lovence.ui.components.TabBar
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject

/** Tabs Home · Explore · SOS · Profile. SOS is not a tab destination: it opens the SOS graph over the shell. */
@Composable
fun ShellScreen(navigationManager: NavigationManager = koinInject()) {
    val tabNav = rememberNavController()
    val entry by tabNav.currentBackStackEntryAsState()
    val selected = when {
        entry?.destination?.hasRoute(ShellRoute.Explore::class) == true -> Tab.Explore
        entry?.destination?.hasRoute(ShellRoute.Profile::class) == true -> Tab.Profile
        else -> Tab.Home
    }
    Column(Modifier.fillMaxSize().background(LovenceTheme.colors.bg)) {
        NavHost(
            tabNav, startDestination = ShellRoute.Home, modifier = Modifier.weight(1f),
            enterTransition = fadeEnter, exitTransition = fadeExit, popEnterTransition = fadeEnter, popExitTransition = fadeExit,
        ) {
            composable<ShellRoute.Home> { HomeScreen() }
            composable<ShellRoute.Explore> { ExploreScreen() }
            composable<ShellRoute.Profile> { ProfileScreen() }
        }
        TabBar(selected, onSelect = { tab ->
            when (tab) {
                Tab.Sos -> navigationManager.restartSos()
                else -> tabNav.navigate(when (tab) { Tab.Explore -> ShellRoute.Explore; Tab.Profile -> ShellRoute.Profile; else -> ShellRoute.Home }) {
                    popUpTo(tabNav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        })
    }
}
