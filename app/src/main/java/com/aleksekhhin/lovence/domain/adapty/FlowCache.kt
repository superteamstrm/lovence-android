package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/**
 * The two placements the first launch needs are fetched at boot, in parallel, so the onboarding
 * flow is ready by the time Welcome's Start is tapped. A failed fetch is retried on the next ask.
 *
 * The per-feature paywalls are deliberately not prefetched: they are only asked for when someone
 * opens Love Palm or Find the words, and two more boot requests to serve a screen most sessions
 * never reach is a worse trade than one fetch at the moment of need. `flow()` caches either way.
 */
interface FlowCache {
    fun prefetch()
    suspend fun flow(placement: Placement): AdaptyFlow?

    /** Whether the placement resolves to anything at all — what [PaywallGate] needs, without the flow itself. */
    suspend fun isAvailable(placement: Placement): Boolean = flow(placement) != null
}

class FlowCacheImpl(private val client: AdaptyClient, private val scope: CoroutineScope) : FlowCache {
    private val pending = mutableMapOf<Placement, Deferred<AdaptyFlow?>>()

    override fun prefetch() { load(Placement.Onboarding); load(Placement.Main) }

    override suspend fun flow(placement: Placement): AdaptyFlow? {
        val first = load(placement)
        // An answer that was already in is yesterday's news if it is a failure: the prefetch at
        // boot may have run without network. Ask once more now, when someone actually needs it —
        // otherwise the gate stays closed until the app is restarted.
        val stale = first.isCompleted
        var got = first.await()
        if (got == null) {
            synchronized(pending) { pending.remove(placement) }
            if (stale) { got = load(placement).await(); if (got == null) synchronized(pending) { pending.remove(placement) } }
        }
        return got
    }

    private fun load(placement: Placement): Deferred<AdaptyFlow?> = synchronized(pending) {
        pending.getOrPut(placement) { scope.async { client.getFlow(placement).getOrNull() } }
    }
}
