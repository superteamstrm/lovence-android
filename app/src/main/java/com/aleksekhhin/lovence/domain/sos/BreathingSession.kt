package com.aleksekhhin.lovence.domain.sos

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BreathPhase(val seconds: Int, val isBig: Boolean) {
    In(4, true), HoldFull(4, true), Out(4, false), HoldEmpty(4, false);
    fun next() = entries[(ordinal + 1) % entries.size]
}

data class BreathState(val phase: BreathPhase = BreathPhase.In, val secondsLeft: Int = 4, val rounds: Int = 0, val running: Boolean = false)

/** Box breathing 4·4·4·4 (docs/motion-breathing.md). One instance per screen, ticking on the owner's scope. */
class BreathingSession(private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(BreathState())
    val state = _state.asStateFlow()
    private var ticker: Job? = null

    fun start() { ticker?.cancel(); _state.value = BreathState(running = true); startTicker() }
    fun pause() { ticker?.cancel(); ticker = null; _state.update { it.copy(running = false) } }
    fun resume() { if (ticker == null) { _state.update { it.copy(running = true) }; startTicker() } }
    fun stop() { ticker?.cancel(); ticker = null; _state.update { it.copy(running = false) } }

    private fun startTicker() {
        ticker = scope.launch {
            while (true) {
                delay(1_000)
                _state.update { s ->
                    if (s.secondsLeft > 1) s.copy(secondsLeft = s.secondsLeft - 1)
                    else {
                        val n = s.phase.next()
                        s.copy(phase = n, secondsLeft = n.seconds, rounds = if (n == BreathPhase.In) s.rounds + 1 else s.rounds)
                    }
                }
            }
        }
    }
}
