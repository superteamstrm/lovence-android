package com.aleksekhhin.lovence.domain.adapty

import com.aleksekhhin.lovence.domain.webfunnel.WebFunnelRepository

/**
 * "Show a paywall before this runs, unless the user is entitled" — port of iOS `PaywallGate`.
 *
 * Only the features that spend tokens per use are gated: Love Palm and Find the words (iOS
 * `flirtone`). Everything else in the app is free, so there is nothing else to ask about.
 *
 * The check is the honest subscription status — `premium` or `premium_web` — plus the review
 * audience's `free_access`, plus the web2app flag.
 *
 * The web2app flag is deliberately a *third* condition rather than a consequence of the first.
 * `premium_web` arrives on the Adapty profile a moment later than the deeplink that announced the
 * buyer, and may not arrive at all on a dead network or a misconfigured billing product (which
 * hands out plain `premium` instead — team Web2App doc §3.4.1). Someone who paid on the website
 * must not meet a paywall while that settles, so the link itself opens the gate. A Play reviewer
 * never meets it either. iOS additionally has an app-wide "use app for free" remote switch, and these
 * placements deliberately ignore it (`PlacementID.ignoresFreeMode`) — the allowance exists to cap
 * a per-request bill that a free-mode switch does nothing about. Android has no such switch and
 * gates nothing else, so porting it now would add a flag with one possible value.
 */
class PaywallGate(
    private val subscription: SubscriptionStateRepository,
    private val flows: FlowCache,
    private val webFunnel: WebFunnelRepository,
) {
    /**
     * The placement whose paywall should be shown before [placement]'s feature runs, or `null`
     * when the feature may run now — either the user is entitled, or neither the placement nor
     * its fallback exists in the dashboard and there is no paywall to show.
     */
    /**
     * Whether this user is past every paywall already — a subscriber, a web2app buyer, or the
     * review audience. Exposed because the first run asks the same question outside this gate:
     * the paywall after the onboarding is skipped for exactly these people (iOS
     * `LaunchViewModel.completeLaunch`), and that decision must not drift from this one.
     */
    fun isEntitled(): Boolean =
        subscription.state.value.isSubscribed || subscription.config.value.freeAccess || webFunnel.isWebUser.value

    suspend fun paywallFor(placement: Placement): Placement? {
        if (isEntitled()) return null
        if (flows.isAvailable(placement)) return placement
        val fallback = placement.fallback ?: return null
        return if (flows.isAvailable(fallback)) fallback else null
    }
}
