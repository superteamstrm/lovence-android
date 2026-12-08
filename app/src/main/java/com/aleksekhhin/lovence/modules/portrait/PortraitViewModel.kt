package com.aleksekhhin.lovence.modules.portrait

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.AnalyticsRepository
import com.aleksekhhin.lovence.data.Event
import com.aleksekhhin.lovence.domain.adapty.Admission
import com.aleksekhhin.lovence.domain.adapty.PaywallGate
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.portrait.Archetype
import com.aleksekhhin.lovence.domain.portrait.PortraitCatalog
import com.aleksekhhin.lovence.domain.portrait.PortraitScoring
import com.aleksekhhin.lovence.domain.portrait.PortraitSketch
import com.aleksekhhin.lovence.domain.portrait.PortraitSketchService
import com.aleksekhhin.lovence.domain.portrait.PortraitSubject
import com.aleksekhhin.lovence.domain.portrait.SketchFailedException
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

sealed interface PortraitStep {
    data object Intro : PortraitStep
    data class Question(val index: Int) : PortraitStep
    /** The eighth step: who the sketch should show. */
    data object Gender : PortraitStep
    data object Loading : PortraitStep
    data class Result(val archetype: Archetype) : PortraitStep
}

/** "Who would you like to see" (iOS `SoulmatePortraitGender`). */
enum class PortraitGender(val titleRes: Int) {
    Man(R.string.portrait_gender_man), Woman(R.string.portrait_gender_woman),
    Neutral(R.string.portrait_gender_neutral), Surprise(R.string.portrait_gender_surprise),
}

/** The AI-drawn sketch on the result (iOS `SoulmateSketchState`). */
sealed interface SketchState {
    data object Idle : SketchState
    data object Drawing : SketchState
    data class Ready(val image: Bitmap) : SketchState
    data object Failed : SketchState
}

/**
 * Intro → seven questions → who to draw → the paywall → a paced "writing" state that holds until
 * the sketch is drawn → result, with the sketch on top (iOS redesign, MT-113).
 *
 * The drawing is one paid image request, so the paywall sits right before it, exactly as in Love
 * Palm; the written portrait itself is free. Nothing is persisted: leaving the screen loses the
 * sketch, and retaking draws a new one (iOS).
 */
class PortraitViewModel(
    private val nav: NavigationManager,
    private val subscription: SubscriptionStateRepository,
    private val analytics: AnalyticsRepository,
    private val gate: PaywallGate,
    private val sketches: PortraitSketchService,
) : ViewModel() {
    val step = MutableStateFlow<PortraitStep>(PortraitStep.Intro)
    val answers = MutableStateFlow<Map<String, String>>(emptyMap())
    val gender = MutableStateFlow<PortraitGender?>(null)
    val stage = MutableStateFlow(0)
    val sketch = MutableStateFlow<SketchState>(SketchState.Idle)
    val questions get() = PortraitCatalog.questions

    /** Seven questions and the "who to draw" step. */
    val totalSteps get() = questions.size + 1

    private var job: Job? = null
    private var sketchJob: Job? = null
    private var waitingForPurchase: Job? = null

    /** What this run draws. Fixed once drawing starts, so "try again" asks for the same portrait. */
    private var drawing: Pair<Archetype, PortraitSubject>? = null

    fun start() = step.update { PortraitStep.Question(0) }
    fun answer(questionId: String, optionId: String) = answers.update { it + (questionId to optionId) }
    fun pickGender(value: PortraitGender) = gender.update { value }

    fun next() {
        val s = step.value as? PortraitStep.Question ?: return
        step.update { if (s.index + 1 < questions.size) PortraitStep.Question(s.index + 1) else PortraitStep.Gender }
    }

    /**
     * "Draw my portrait". Entitled users go straight to the drawing; everyone else meets the
     * paywall, and the drawing starts by itself once the purchase lands. The wait is dropped as
     * soon as the screen moves off this step, and the step is checked again before firing: coming
     * back without buying and subscribing from Profile later must not draw anything unasked.
     */
    fun draw() {
        val picked = gender.value ?: return
        // A second tap landing before the button is gone must not submit a second paid drawing.
        if (step.value !is PortraitStep.Gender) return
        stopWaitingForPurchase()
        waitingForPurchase = viewModelScope.launch {
            // The main paywall, not a placement of its own (Anna, 2026-12-08): iOS has a separate
            // `portrait` one, but here there is nothing it would show differently.
            when (val admission = gate.admit(Placement.Main)) {
                Admission.Open -> write(picked)
                // No paywall could be loaded and nothing is paid for: stay on this step (iOS `requiresSubscription`).
                Admission.Closed -> Unit
                is Admission.Paywall -> {
                    analytics.logEvent(Event.portrait_paywall_shown)
                    nav.navigate(Route.Flow(admission.placement.name))
                    subscription.state.first { it.isSubscribed }
                    if (step.value is PortraitStep.Gender) write(picked)
                }
            }
        }
    }

    private fun write(picked: PortraitGender) {
        if (step.value !is PortraitStep.Gender) return
        job?.cancel()
        val archetype = PortraitScoring.rank(answers.value).first()
        val subject = when (picked) {
            PortraitGender.Man -> PortraitSubject.Man
            PortraitGender.Woman -> PortraitSubject.Woman
            PortraitGender.Neutral -> PortraitSubject.Androgynous
            PortraitGender.Surprise -> if (Random.nextBoolean()) PortraitSubject.Man else PortraitSubject.Woman
        }
        drawing = archetype to subject
        step.update { PortraitStep.Loading }; stage.value = 0
        startSketch()
        job = viewModelScope.launch {
            // Two stages on a clock; the last one holds until the sketch is drawn, or has failed —
            // the result then offers to try again.
            repeat(2) { delay(STAGE_MS); stage.update { it + 1 } }
            sketchJob?.join()
            delay(STAGE_MS); stage.update { it + 1 }
            analytics.logEvent(Event.portrait_completed, mapOf("result" to archetype.key))
            step.update { PortraitStep.Result(archetype) }
        }
    }

    private fun startSketch() {
        val (archetype, subject) = drawing ?: return
        val prompt = PortraitSketch.prompt(archetype, answers.value[PortraitSketch.ENERGY_QUESTION_ID], subject)
        val model = subscription.config.value.portraitModel.ifBlank { PortraitSketch.DEFAULT_MODEL }
        sketchJob?.cancel()
        sketch.value = SketchState.Drawing
        sketchJob = viewModelScope.launch {
            try {
                val bytes = sketches.draw(prompt, model)
                val image = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
                    ?: throw SketchFailedException("not an image")
                sketch.value = SketchState.Ready(image)
                analytics.logEvent(Event.portrait_sketch_drawn, mapOf("model" to model))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sketch.value = SketchState.Failed
                analytics.logEvent(Event.portrait_sketch_failed, mapOf("model" to model, "reason" to (e.message ?: e.javaClass.simpleName)))
            }
        }
    }

    /** After a failed drawing. Not gated again: it is a retry of something already paid for (iOS, and Love Palm here). */
    fun retrySketch() {
        if (sketch.value != SketchState.Failed) return
        analytics.logEvent(Event.portrait_sketch_retry)
        startSketch()
    }

    fun saved() = analytics.logEvent(Event.portrait_saved)
    fun shared() = analytics.logEvent(Event.portrait_shared)

    fun back() {
        when (val s = step.value) {
            is PortraitStep.Question -> if (s.index == 0) step.update { PortraitStep.Intro } else step.update { PortraitStep.Question(s.index - 1) }
            PortraitStep.Gender -> { stopWaitingForPurchase(); step.update { PortraitStep.Question(questions.size - 1) } }
            PortraitStep.Loading -> { job?.cancel(); sketchJob?.cancel(); sketch.value = SketchState.Idle; step.update { PortraitStep.Gender } }
            else -> nav.goBack()
        }
    }

    fun finish() = nav.goBack()

    private fun stopWaitingForPurchase() { waitingForPurchase?.cancel(); waitingForPurchase = null }

    private companion object { const val STAGE_MS = 900L }
}
