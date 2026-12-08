package com.aleksekhhin.lovence.modules.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.PaywallGate
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.profile.ProfileRepository
import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The launch screen's loader, ported from iOS `LaunchViewModel`.
 *
 * The bar is not a lie dressed as progress, and not honest progress either: it is a fixed curve
 * over a real wait. It climbs to [PHASE1_TARGET] over [PHASE1_S], crawls to [PHASE2_TARGET] over
 * the next [PHASE2_S], and the moment the app knows what to show first it runs to the end in
 * [FINISH_S]. Nothing can hold it past [CEILING_S].
 *
 * What it waits for is narrower than iOS's gate on purpose. iOS blocks on the whole Adapty
 * integration, which costs an offline user the full ceiling. Only one of our four first screens
 * reads a placement — the onboarding, to learn whether the remote config wants its own flow
 * instead — so that is the only thing worth waiting for. Subscription status is deliberately not
 * waited on: no first screen branches on it, and both places that do (the paywall gate, the
 * Profile row) cope with it arriving a second later.
 */
class SplashViewModel(
    private val prefs: PreferencesRepository,
    private val profile: ProfileRepository,
    private val flows: FlowCache,
    private val webFunnel: WebFunnelRepository,
    private val gate: PaywallGate,
) : ViewModel() {
    private val _progress = MutableStateFlow(0f)
    val progress = _progress.asStateFlow()

    /**
     * Where to go once the wait is over — state, not an event, and that is the point.
     *
     * It used to call `nav.replace` directly. `NavigationManager` delivers through
     * `receiveAsFlow`, which hands each command to exactly one collector and loses it if that
     * collector is cancelled mid-delivery — which is what an Activity recreation does. The splash
     * then sat forever with a full bar and no way to retry, because `started` blocks a second run.
     * As state it survives recreation and the screen simply asks again.
     */
    private val _next = MutableStateFlow<Route?>(null)
    val next = _next.asStateFlow()
    private var started = false

    fun start() {
        if (started) return
        started = true
        viewModelScope.launch {
            val ready = viewModelScope.launch { awaitFirstScreen() }
            val startedAt = System.nanoTime()
            while (ready.isActive) {
                _progress.value = ramp(secondsSince(startedAt))
                delay(TICK_MS)
            }
            finish(from = _progress.value)
            _next.value = destination()
        }
    }

    /** Whatever the screen we are about to show needs in order to be the right screen. */
    private suspend fun awaitFirstScreen() {
        // Give AppsFlyer its moment to deliver a deferred FunnelFox deeplink, so a buyer who paid
        // on the website is recognised before the first screen is chosen.
        //
        // The wait runs until the onboarding is finished, not just on the first launch. A buyer
        // who installs through the link, opens the app and closes it again a second later — before
        // AppsFlyer has answered — would otherwise be read as unpaid on the next launch and shown
        // the paywall, with the link landing while he is already looking at it. AppsFlyer repeats
        // the install's data on every launch, so the identity is still coming; it only has to be
        // waited for. It costs an already-known buyer nothing (`awaitFirstLink` returns at once on
        // a stored identity) and an ordinary user the time AppsFlyer needs to say "no deeplink".
        if (!prefs.hasFinishedOnboarding()) withTimeoutOrNull(WEB_FUNNEL_S.seconds) { webFunnel.awaitFirstLink() }
        val next = destination()
        val readsAPlacement = next is Route.Onboarding || next is Route.Flow
        if (readsAPlacement) withTimeoutOrNull(CEILING_S.seconds) { flows.flow(Placement.Onboarding) }
    }

    /**
     * The same choice `AppNavHost` used to make inline, now made once the wait is over.
     *
     * A web2app buyer goes through Welcome and the onboarding like anyone else — only the paywall
     * is skipped. That is how iOS does it (`LaunchViewModel.completeLaunch`: "Welcome → onboarding
     * (its paywall is skipped for subscribers) → main"), and the reason is the onboarding's
     * answers: the goal and the stage drive Home's line, Explore, Clarity and Profile. Skip the
     * questions and the person who paid gets the app on defaults, which is backwards.
     */
    private fun destination(): Route = when {
        !prefs.hasSeenWelcome() -> Route.Welcome
        !profile.answers.value.isComplete -> Route.Onboarding
        !prefs.hasFinishedOnboarding() -> if (gate.isEntitled()) Route.Shell else Route.Flow(Placement.Onboarding.name, afterOnboarding = true)
        else -> Route.Shell
    }

    private fun ramp(elapsed: Double): Float = when {
        elapsed < PHASE1_S -> (elapsed / PHASE1_S * PHASE1_TARGET)
        elapsed < PHASE1_S + PHASE2_S -> PHASE1_TARGET + (elapsed - PHASE1_S) / PHASE2_S * (PHASE2_TARGET - PHASE1_TARGET)
        else -> PHASE2_TARGET
    }.toFloat()

    /** Runs the bar out to full, then holds a beat so the end of the animation is seen, not jumped over. */
    private suspend fun finish(from: Float) {
        val startedAt = System.nanoTime()
        while (true) {
            val t = secondsSince(startedAt) / FINISH_S
            if (t >= 1.0) break
            _progress.value = (from + (1f - from) * t).toFloat()
            delay(TICK_MS)
        }
        _progress.value = 1f
        delay(POST_FINISH_MS)
    }

    private fun secondsSince(nanos: Long) = (System.nanoTime() - nanos) / 1_000_000_000.0

    private companion object {
        const val TICK_MS = 16L            // ~60 fps, as iOS
        const val PHASE1_S = 7.0
        const val PHASE1_TARGET = 0.80
        const val PHASE2_S = 10.0
        const val PHASE2_TARGET = 0.95
        const val FINISH_S = 1.2
        const val POST_FINISH_MS = 300L
        const val CEILING_S = 18

        /**
         * How long the first launch waits for a deferred FunnelFox deeplink. Short on purpose: an
         * ordinary install reports "no deeplink" in well under a second, and this is the cost paid
         * only when AppsFlyer answers neither way.
         */
        const val WEB_FUNNEL_S = 5
        val Int.seconds get() = this * 1000L
    }
}
