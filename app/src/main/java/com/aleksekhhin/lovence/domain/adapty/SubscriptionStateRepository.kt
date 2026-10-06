package com.aleksekhhin.lovence.domain.adapty

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubscriptionState(val isSubscribed: Boolean = false, val isKnown: Boolean = false)

/** Single source of truth for "is this user on Plus". Fed by the profile listener and one getProfile at boot. */
interface SubscriptionStateRepository {
    val state: StateFlow<SubscriptionState>
    fun start()
}

class SubscriptionStateRepositoryImpl(private val client: AdaptyClient, private val scope: CoroutineScope) : SubscriptionStateRepository {
    private val _state = MutableStateFlow(SubscriptionState())
    override val state = _state.asStateFlow()

    override fun start() {
        client.setOnProfileUpdated { p -> _state.update { SubscriptionState(p.isSubscribed(), isKnown = true) } }
        scope.launch { client.getProfile().onSuccess { p -> _state.update { SubscriptionState(p.isSubscribed(), isKnown = true) } } }
    }
}
