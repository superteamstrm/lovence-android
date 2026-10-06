package com.aleksekhhin.lovence.modules.sos.simulator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.ai.ReflectionService
import com.aleksekhhin.lovence.domain.ai.SimStep
import com.aleksekhhin.lovence.domain.ai.SimulationScript
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SimState(
    val myMessage: String = "",
    val myMeta: String = "Sending…",
    val replies: List<SimStep.Reply> = emptyList(),
    val typing: Boolean = false,
    val question: Boolean = false,
)

/** Plays the script from ReflectionService on its timeline; `instant` (Reduce Motion) jumps to the end. */
class SimulatorViewModel(private val reflection: ReflectionService) : ViewModel() {
    private val _state = MutableStateFlow(SimState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    fun play(draft: String, instant: Boolean) {
        if (job != null) return
        job = viewModelScope.launch {
            val script: SimulationScript = reflection.simulateReply(draft)
            _state.value = SimState(myMessage = script.myMessage)
            var elapsed = 0L
            script.steps.forEach { (at, step) ->
                if (!instant) { delay(at - elapsed); elapsed = at }
                _state.update { s ->
                    when (step) {
                        is SimStep.Meta -> s.copy(myMeta = step.text)
                        SimStep.Typing -> s.copy(typing = true)
                        is SimStep.Reply -> s.copy(typing = false, replies = s.replies + step)
                        SimStep.Question -> s.copy(typing = false, question = true)
                    }
                }
            }
        }
    }
}
