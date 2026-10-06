package com.aleksekhhin.lovence.modules.sos.pause

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.sos.BreathingSession

/** Owns the breathing session; the app going to background pauses it (spec §6 "proposed", adopted). */
class PauseViewModel : ViewModel() {
    val session = BreathingSession(viewModelScope)
    init { session.start() }
    fun toggle() = if (session.state.value.running) session.pause() else session.resume()
    fun onBackground() = session.pause()
    override fun onCleared() = session.stop()
}
