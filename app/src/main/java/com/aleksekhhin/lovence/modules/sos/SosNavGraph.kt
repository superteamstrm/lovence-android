package com.aleksekhhin.lovence.modules.sos

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.aleksekhhin.lovence.modules.sos.kept.KeptScreen
import com.aleksekhhin.lovence.modules.sos.letters.LettersScreen
import com.aleksekhhin.lovence.modules.sos.options.OptionsScreen
import com.aleksekhhin.lovence.modules.sos.pause.PauseScreen
import com.aleksekhhin.lovence.modules.sos.reasons.ReasonsScreen
import com.aleksekhhin.lovence.modules.sos.simulator.SimulatorScreen
import com.aleksekhhin.lovence.modules.sos.vault.VaultScreen
import com.aleksekhhin.lovence.modules.sos.views.LeaveSheet
import com.aleksekhhin.lovence.modules.sos.views.TalkToHumanSheet
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.navigation.SosRoute
import com.aleksekhhin.lovence.navigation.enterUp
import com.aleksekhhin.lovence.navigation.exitDown
import org.koin.androidx.compose.koinViewModel

/** The SOS graph. Start = Pause: every entry opens on grounding, never on remembered state. */
fun NavGraphBuilder.sosGraph(nav: NavHostController) {
    navigation<Route.Sos>(startDestination = SosRoute.Pause, enterTransition = enterUp, popExitTransition = exitDown) {
        composable<SosRoute.Pause> { e -> SosHost(nav, e) { vm -> PauseScreen(vm) } }
        composable<SosRoute.Options> { e -> SosHost(nav, e) { vm -> OptionsScreen(vm) } }
        composable<SosRoute.Vault> { e -> SosHost(nav, e) { vm -> VaultScreen(vm) } }
        composable<SosRoute.Kept> { e -> SosHost(nav, e) { vm -> KeptScreen(vm, e.toRoute<SosRoute.Kept>().fromReasons) } }
        composable<SosRoute.Letters> { e -> SosHost(nav, e) { vm -> LettersScreen(vm) } }
        composable<SosRoute.Simulator> { e -> SosHost(nav, e) { vm -> SimulatorScreen(vm) } }
        composable<SosRoute.Reasons> { e -> SosHost(nav, e) { vm -> ReasonsScreen(vm) } }
    }
}

/** Gives every SOS screen the graph-scoped flow VM and overlays the two flow-level sheets. */
@Composable
private fun SosHost(nav: NavHostController, entry: NavBackStackEntry, content: @Composable (SosFlowViewModel) -> Unit) {
    // Resolve the graph entry by id, not by route: the route lookup threw "current destination is null" while a
    // screen was being popped. Fall back to the entry itself rather than crash (a new VM instance, never a crash).
    val parentId = entry.destination.parent?.id
    val owner = remember(entry) { parentId?.let { id -> runCatching { nav.getBackStackEntry(id) }.getOrNull() } ?: entry }
    val vm: SosFlowViewModel = koinViewModel(viewModelStoreOwner = owner)
    val s by vm.state.collectAsStateWithLifecycle()
    content(vm)
    if (s.showHuman) TalkToHumanSheet(onDismiss = vm::dismissHuman, onSafety = vm::openSafety, onLeave = vm::leave)
    if (s.showLeave) LeaveSheet(onDismiss = vm::dismissLeave, onLeave = vm::leave, onKeepWriting = vm::keepWriting)
}
