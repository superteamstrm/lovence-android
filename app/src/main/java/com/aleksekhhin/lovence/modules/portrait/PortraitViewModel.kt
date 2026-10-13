package com.aleksekhhin.lovence.modules.portrait

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.portrait.Archetype
import com.aleksekhhin.lovence.domain.portrait.PortraitCatalog
import com.aleksekhhin.lovence.domain.portrait.PortraitScoring
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PortraitStep {
    data object Intro : PortraitStep
    data class Question(val index: Int) : PortraitStep
    data object Loading : PortraitStep
    data class Result(val archetype: Archetype) : PortraitStep
}

/** Intro → seven questions → paced "writing" state → result. Nothing is persisted: retaking always starts fresh (iOS). */
class PortraitViewModel(private val nav: NavigationManager, subscription: SubscriptionStateRepository, private val analytics: AnalyticsRepository) : ViewModel() {
    val step = MutableStateFlow<PortraitStep>(PortraitStep.Intro)
    val answers = MutableStateFlow<Map<String, String>>(emptyMap())
    val stage = MutableStateFlow(0)
    val subscribed = subscription.state.map { it.isSubscribed }.stateIn(viewModelScope, SharingStarted.Eagerly, subscription.state.value.isSubscribed)
    private var job: Job? = null
    val questions get() = PortraitCatalog.questions

    fun start() = step.update { PortraitStep.Question(0) }
    fun answer(questionId: String, optionId: String) = answers.update { it + (questionId to optionId) }
    fun next() {
        val s = step.value as? PortraitStep.Question ?: return
        if (s.index + 1 < questions.size) step.update { PortraitStep.Question(s.index + 1) } else write()
    }
    private fun write() {
        step.update { PortraitStep.Loading }; stage.value = 0
        job = viewModelScope.launch {
            repeat(3) { delay(900); stage.update { it + 1 } }
            val result = PortraitScoring.rank(answers.value).first()
            analytics.logEvent(Event.portrait_completed, mapOf("result" to result.key))
            step.update { PortraitStep.Result(result) }
        }
    }
    fun back() {
        when (val s = step.value) {
            is PortraitStep.Question -> if (s.index == 0) step.update { PortraitStep.Intro } else step.update { PortraitStep.Question(s.index - 1) }
            PortraitStep.Loading -> { job?.cancel(); step.update { PortraitStep.Question(questions.size - 1) } }
            else -> nav.goBack()
        }
    }
    fun unlock() { analytics.logEvent(Event.portrait_unlock); nav.navigate(Route.Flow(Placement.Main.name)) }
    fun finish() = nav.goBack()
}
