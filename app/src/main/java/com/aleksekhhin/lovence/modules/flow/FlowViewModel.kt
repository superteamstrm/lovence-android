package com.aleksekhhin.lovence.modules.flow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.models.AdaptyFlow
import com.adapty.ui.AdaptyUI
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.adapty.AdaptyClient
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FlowUiState {
    data object Loading : FlowUiState
    data class Ready(val flow: AdaptyFlow, val config: AdaptyUI.FlowConfiguration) : FlowUiState
}

/**
 * One Adapty flow on screen. Onboarding placement: Welcome → this → (open_main_paywall) main
 * paywall → app. Main placement: a paywall opened from inside the app. The flow never blocks the
 * app: no flow, an error or a close all lead forward.
 */
class FlowViewModel(
    private val placement: Placement,
    /** Main paywall reached from the onboarding: leaving it clears the stack; from inside the app it just goes back. */
    private val afterOnboarding: Boolean,
    private val cache: FlowCache,
    private val client: AdaptyClient,
    private val subscription: SubscriptionStateRepository,
    private val prefs: PreferencesRepository,
    private val nav: NavigationManager,
    private val analytics: AnalyticsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<FlowUiState>(FlowUiState.Loading)
    val state = _state.asStateFlow()
    private var ended = false

    init {
        viewModelScope.launch {
            val flow = cache.flow(placement) ?: return@launch onError()
            val config = client.getFlowConfiguration(flow).getOrNull() ?: return@launch onError()
            client.logShowFlow(flow)
            analytics.logEvent(if (placement == Placement.Onboarding) Event.onboarding_flow_shown else Event.paywall_shown, mapOf("placement" to placement.id, "flow" to flow.name))
            _state.value = FlowUiState.Ready(flow, config)
        }
    }

    /** Builder button `open_main_paywall`: onboarding is over, show the main paywall unless subscribed. */
    fun onCustomAction(id: String) {
        if (id == ACTION_OPEN_MAIN_PAYWALL) finishOnboardingThen { if (subscription.state.value.isSubscribed || subscription.config.value.freeAccess) nav.popToShell() else nav.navigate(Route.Flow(Placement.Main.name, afterOnboarding = true)) }
    }

    /** The paywall's close button: forward into the app, never back to the onboarding. */
    fun onClose() { analytics.logEvent(Event.paywall_closed, mapOf("placement" to placement.id)); finishOnboardingThen { leave() } }

    fun onPurchased() { analytics.logEvent(Event.purchase_success, mapOf("placement" to placement.id)); finishOnboardingThen { leave() } }

    fun onRestored(isSubscribed: Boolean) { if (isSubscribed) finishOnboardingThen { leave() } }

    /** No flow or a rendering error: the user is never left without a way forward. */
    fun onError() = when (placement) {
        // After the native onboarding the paywall is this flow's own layout (screenType adaptyFlow); with no flow there is nothing to sell yet → app.
        Placement.Onboarding -> if (afterOnboarding) onClose() else onCustomAction(ACTION_OPEN_MAIN_PAYWALL)
        // GeneralConfig is config-only and never routed to; closing is the harmless answer if it ever is.
        Placement.Main, Placement.LovePalm, Placement.FlirtOne, Placement.Portrait, Placement.GeneralConfig -> onClose()
    }

    /**
     * Every paywall but the onboarding one is pushed on top of the screen that asked for it, so
     * leaving means going back to that screen — Love Palm has a photo waiting on it, and Find the
     * words a set of screenshots. Popping to the shell would throw both away.
     */
    private fun leave() { if (placement != Placement.Onboarding && !afterOnboarding) nav.goBack() else nav.popToShell() }

    private fun finishOnboardingThen(then: () -> Unit) {
        if (ended) return
        ended = true
        if (placement == Placement.Onboarding) { prefs.setHasFinishedOnboarding(true); analytics.logEvent(Event.onboarding_finished) }
        then()
    }

    private companion object { const val ACTION_OPEN_MAIN_PAYWALL = "open_main_paywall" }
}
