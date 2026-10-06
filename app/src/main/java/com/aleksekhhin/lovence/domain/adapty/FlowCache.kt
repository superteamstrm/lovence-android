package com.aleksekhhin.lovence.domain.adapty

import com.adapty.models.AdaptyFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/**
 * Both placements are fetched once at boot, in parallel, so the onboarding flow is ready by the
 * time Welcome's Start is tapped. A failed fetch is retried on the next ask.
 */
interface FlowCache {
    fun prefetch()
    suspend fun flow(placement: Placement): AdaptyFlow?
}

class FlowCacheImpl(private val client: AdaptyClient, private val scope: CoroutineScope) : FlowCache {
    private val pending = mutableMapOf<Placement, Deferred<AdaptyFlow?>>()

    override fun prefetch() { Placement.entries.forEach { load(it) } }

    override suspend fun flow(placement: Placement): AdaptyFlow? {
        val got = load(placement).await()
        if (got == null) synchronized(pending) { pending.remove(placement) }
        return got
    }

    private fun load(placement: Placement): Deferred<AdaptyFlow?> = synchronized(pending) {
        pending.getOrPut(placement) { scope.async { client.getFlow(placement).getOrNull() } }
    }
}
