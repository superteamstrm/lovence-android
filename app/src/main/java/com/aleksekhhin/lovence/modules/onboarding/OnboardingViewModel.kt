package com.aleksekhhin.lovence.modules.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.domain.adapty.FlowCache
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.remoteValue
import com.aleksekhhin.lovence.domain.profile.FeelingNow
import com.aleksekhhin.lovence.domain.profile.Goal
import com.aleksekhhin.lovence.domain.profile.HardEvening
import com.aleksekhhin.lovence.domain.profile.HardestTime
import com.aleksekhhin.lovence.domain.profile.ProfileAnswers
import com.aleksekhhin.lovence.domain.profile.ProfileRepository
import com.aleksekhhin.lovence.domain.profile.TimeSince
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The native onboarding, `onboardingType = "default"` (team doc §2). Six questions → result → the
 * paywall of the onboarding flow. If the onboarding flow's remote config says `adaptyFlow`, the
 * Adapty-drawn onboarding replaces this one.
 */
class OnboardingViewModel(
    private val profile: ProfileRepository,
    private val cache: FlowCache,
    private val nav: NavigationManager,
    private val analytics: AnalyticsRepository,
    private val prefs: com.aleksekhhin.lovence.data.PreferencesRepository,
    private val gate: com.aleksekhhin.lovence.domain.adapty.PaywallGate,
) : ViewModel() {
    /** 0–5 = questions, 6 = result. */
    val step = MutableStateFlow(0)
    val draft = MutableStateFlow(profile.answers.value.takeIf { !it.isComplete } ?: ProfileAnswers())
    private var swapped = false

    init {
        viewModelScope.launch {
            val type = cache.flow(Placement.Onboarding)?.remoteValue(KEY_ONBOARDING_TYPE)
            if (type == TYPE_ADAPTY_FLOW && step.value == 0 && !swapped) { swapped = true; nav.navigate(Route.Flow(Placement.Onboarding.name)) }
        }
    }

    fun pickFeeling(f: FeelingNow) { draft.update { it.copy(feeling = f) }; advance() }
    fun toggleEvening(e: HardEvening) = draft.update { it.copy(hardEvenings = if (e in it.hardEvenings) it.hardEvenings - e else it.hardEvenings + e) }
    fun pickGoal(g: Goal) = draft.update { it.copy(goal = g) }
    fun pickTime(t: TimeSince) { draft.update { it.copy(timeSince = t) }; advance() }
    fun toggleRule(i: Int) = draft.update { it.copy(contactRule = if (i in it.contactRule) it.contactRule - i else (it.contactRule + i).sorted()) }
    fun pickHardest(h: HardestTime) = draft.update { it.copy(hardestTime = h) }

    fun advance() {
        analytics.logEvent(Event.onboarding_question_answered, mapOf("question" to step.value + 1))
        if (step.value == 5) { profile.save(draft.value.copy(completedAt = System.currentTimeMillis())); analytics.logEvent(Event.onboarding_result_view, mapOf("stage" to draft.value.stage.name, "goal" to (draft.value.goal?.name ?: ""))) }
        step.update { it + 1 }
    }
    fun back() { if (step.value > 0) step.update { it - 1 } else nav.goBack() }

    /**
     * Result CTA: on to the paywall of the onboarding flow; FlowViewModel marks the onboarding
     * finished when it leaves.
     *
     * Unless there is nothing left to sell — a subscriber, a web2app buyer or the review audience
     * goes straight into the app, and the onboarding is marked finished here instead, since the
     * paywall screen that would normally do it is never opened. Same condition as the splash and
     * the feature gate, so the three cannot drift apart.
     */
    fun finish(startTonight: Boolean) {
        analytics.logEvent(Event.onboarding_result_action, mapOf("action" to if (startTonight) "start" else "skip"))
        if (gate.isEntitled()) {
            prefs.setHasFinishedOnboarding(true)
            analytics.logEvent(Event.onboarding_finished)
            nav.popToShell()
            return
        }
        nav.navigate(Route.Flow(Placement.Onboarding.name, afterOnboarding = true))
    }

    companion object { const val KEY_ONBOARDING_TYPE = "onboardingType"; const val TYPE_ADAPTY_FLOW = "adaptyFlow"; const val TYPE_DEFAULT = "default" }
}
