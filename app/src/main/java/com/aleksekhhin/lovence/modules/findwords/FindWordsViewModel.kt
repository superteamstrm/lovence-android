package com.aleksekhhin.lovence.modules.findwords

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.network.BackendException
import com.aleksekhhin.lovence.data.network.ImageEncoder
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface WordsStep {
    data object Start : WordsStep
    data object Input : WordsStep
    data object Loading : WordsStep
    data class Error(val unreadable: Boolean) : WordsStep
    data class Result(val replies: List<String>) : WordsStep
}

/** Find the words: mode + tone → screenshot(s) → replies. Screenshots live in memory only; History keeps the request and the reply. */
class FindWordsViewModel(
    private val service: FindWordsService, private val repo: FindWordsRepository, private val encoder: ImageEncoder,
    private val profile: ProfileRepository, private val urges: UrgesRepository, private val nav: NavigationManager,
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

    fun pickMode(m: WordsMode) = mode.update { m }
    fun pickTone(t: WordsTone) = tone.update { t }
    fun toInput() { if (mode.value != null) step.update { WordsStep.Input } }
    fun addScreenshot(uri: Uri?) { uri?.let { encoder.load(it) }?.let { b -> screenshots.update { (it + b).take(5) } } }
    fun removeScreenshots() = screenshots.update { emptyList() }

    fun find() {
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

    fun back() { when (step.value) { WordsStep.Start -> nav.goBack(); WordsStep.Input -> step.update { WordsStep.Start }; is WordsStep.Error -> step.update { WordsStep.Input }; else -> step.update { WordsStep.Input } } }
    fun openHistory() = nav.navigate(Route.FindWordsHistory)
    fun newRequest() { screenshots.value = emptyList(); theirMessage.value = ""; context.value = ""; step.update { WordsStep.Start } }
}
