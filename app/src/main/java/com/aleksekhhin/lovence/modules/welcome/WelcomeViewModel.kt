package com.aleksekhhin.lovence.modules.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class WelcomeViewModel(
    private val prefs: PreferencesRepository,
    private val nav: NavigationManager,
    subscription: SubscriptionStateRepository,
) : ViewModel() {
    /** Whether web plans exist at all; while false there is nothing for sign-in to claim. */
    val webSubscription = subscription.config
        .map { it.webSubscription }
        .stateIn(viewModelScope, SharingStarted.Eagerly, subscription.config.value.webSubscription)

    fun onStart() { prefs.setHasSeenWelcome(true); nav.navigate(Route.Onboarding) }
    /** Email sign-in, as in iOS: it claims a plan bought on the website. */
    fun onHaveAccount() = nav.navigate(Route.SignIn)
}
