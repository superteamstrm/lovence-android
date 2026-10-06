package com.aleksekhhin.lovence.modules.welcome

import androidx.lifecycle.ViewModel
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route

class WelcomeViewModel(private val prefs: PreferencesRepository, private val nav: NavigationManager) : ViewModel() {
    fun onStart() { prefs.setHasSeenWelcome(true); nav.navigate(Route.Onboarding) }
    /** Accounts arrive with the backend; the button is shown for layout parity and does nothing yet. */
    fun onHaveAccount() = Unit
}
