package com.aleksekhhin.lovence.modules.findwords

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import com.aleksekhhin.lovence.data.network.BackendException
import com.aleksekhhin.lovence.data.network.ImageEncoder
import com.aleksekhhin.lovence.domain.adapty.PaywallGate
import com.aleksekhhin.lovence.domain.adapty.Placement
import com.aleksekhhin.lovence.domain.adapty.SubscriptionStateRepository
import com.aleksekhhin.lovence.domain.findwords.FindWordsRepository
import com.aleksekhhin.lovence.domain.findwords.FindWordsService
import com.aleksekhhin.lovence.domain.findwords.WordsMode
import com.aleksekhhin.lovence.domain.findwords.WordsRequest
import com.aleksekhhin.lovence.domain.findwords.WordsTone
import com.aleksekhhin.lovence.domain.profile.ProfileRepository
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface WordsStep {
    data object Start : WordsStep
    data object Input : WordsStep
    data object Loading : WordsStep
    data class Error(val unreadable: Boolean) : WordsStep
    data class Result(val replies: List<String>) : WordsStep
}

/**
 * Find the words: mode + tone → screenshot(s) → replies. Screenshots live in memory only; History
 * keeps the request and the reply.
 *
 * Generating the replies costs tokens, so it sits behind [PaywallGate] at the same point as iOS
 * (`FlirtOneViewModel`): after the screenshots are in, before the request goes out. Reading the
 * history of replies already paid for is free.
 */
class FindWordsViewModel(
    private val service: FindWordsService, private val repo: FindWordsRepository, private val encoder: ImageEncoder,
    private val profile: ProfileRepository, private val urges: UrgesRepository, private val nav: NavigationManager,
    private val subscription: SubscriptionStateRepository, private val gate: PaywallGate,
) : ViewModel() {
    val step = MutableStateFlow<WordsStep>(WordsStep.Start)
    val mode = MutableStateFlow<WordsMode?>(null)
    val tone = MutableStateFlow(WordsTone.Warm)
    val screenshots = MutableStateFlow<List<Bitmap>>(emptyList())
    val theirMessage = MutableStateFlow("")
    val context = MutableStateFlow("")
    val shown = MutableStateFlow(1)      // replies revealed on the result screen
    val outcome = MutableStateFlow<WordsRequest.Outcome?>(null)
    val goal get() = profile.answers.value.goal
    private var waitingForPurchase: Job? = null

    fun pickMode(m: WordsMode) = mode.update { m }
    fun pickTone(t: WordsTone) = tone.update { t }
    fun toInput() { if (mode.value != null) step.update { WordsStep.Input } }
    fun addScreenshot(uri: Uri?) { uri?.let { encoder.load(it) }?.let { b -> screenshots.update { (it + b).take(5) } } }
    fun removeScreenshots() = screenshots.update { emptyList() }

    /**
     * What the "find the words" button calls. Entitled users go straight to [request]; everyone
     * else meets the paywall and the request fires by itself once the purchase lands. The wait is
     * cancelled when the screen leaves Input and re-checks the step before firing, so subscribing
     * later from somewhere else cannot spend a request nobody asked for.
     */
    fun find() {
        if (mode.value == null || screenshots.value.isEmpty()) return
        stopWaitingForPurchase()
        waitingForPurchase = viewModelScope.launch {
            when (val admission = gate.admit(Placement.FlirtOne)) {
                com.aleksekhhin.lovence.domain.adapty.Admission.Open -> request()
                com.aleksekhhin.lovence.domain.adapty.Admission.Closed -> Unit   // no paywall could be loaded: a paid request is not handed out for free
                is com.aleksekhhin.lovence.domain.adapty.Admission.Paywall -> {
                    nav.navigate(Route.Flow(admission.placement.name))
                    subscription.state.first { it.isSubscribed }
                    if (step.value == WordsStep.Input) request()
                }
            }
        }
    }

    private fun stopWaitingForPurchase() { waitingForPurchase?.cancel(); waitingForPurchase = null }

    /** The request itself. A retry after a failed generation is not gated again (iOS does the same). */
    fun request() {
        val m = mode.value ?: return
        if (screenshots.value.isEmpty()) return
        step.update { WordsStep.Loading }; outcome.value = null; shown.value = 1
        viewModelScope.launch {
            runCatching { service.suggest(screenshots.value, m, tone.value, goal, theirMessage.value, context.value) }
                .onSuccess { r -> step.update { if (r.isEmpty()) WordsStep.Error(unreadable = true) else WordsStep.Result(r) } }
                .onFailure { e -> step.update { WordsStep.Error(unreadable = (e as? BackendException)?.let { it.isContentRefused || it.status == 400 } == true) } }
        }
    }

    fun showMore(total: Int) = shown.update { minOf(total, it + 3) }

    /** Copy = the request lands in History with the reply that went out. */
    fun copied(reply: String) = record(reply, WordsRequest.Outcome.Copied)
    /** The quiet exit: nothing sent, logged as an urge held (counts for you), then back. */
    fun dontReply(firstReply: String) { viewModelScope.launch { urges.logHeld("find_words") }; record(firstReply, WordsRequest.Outcome.DidNotReply); nav.goBack() }

    private fun record(reply: String, o: WordsRequest.Outcome) {
        if (outcome.value != null) return
        outcome.value = o
        val m = mode.value ?: return
        viewModelScope.launch { repo.add(m, tone.value, theirMessage.value.trim(), reply, o) }
    }

    fun back() { stopWaitingForPurchase(); when (step.value) { WordsStep.Start -> nav.goBack(); WordsStep.Input -> step.update { WordsStep.Start }; is WordsStep.Error -> step.update { WordsStep.Input }; else -> step.update { WordsStep.Input } } }
    fun openHistory() = nav.navigate(Route.FindWordsHistory)
    fun newRequest() { stopWaitingForPurchase(); screenshots.value = emptyList(); theirMessage.value = ""; context.value = ""; step.update { WordsStep.Start } }
}
