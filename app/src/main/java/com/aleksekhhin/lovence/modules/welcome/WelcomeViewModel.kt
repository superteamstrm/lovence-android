package com.aleksekhhin.lovence.modules.welcome

import androidx.lifecycle.ViewModel
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route

class WelcomeViewModel(private val prefs: PreferencesRepository, private val nav: NavigationManager) : ViewModel() {
    fun onStart() { prefs.setHasSeenWelcome(true); nav.navigate(Route.Onboarding) }
    /** Email sign-in, as in iOS: it claims a plan bought on the website. */
    fun onHaveAccount() = nav.navigate(Route.SignIn)
}
