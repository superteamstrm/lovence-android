package com.aleksekhhin.lovence.modules.sos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.Draft
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.navigation.SosRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SosFlowState(
    val draft: String = "",
    val restoredAt: Long? = null,
    val lastKeptText: String = "",
    val showHuman: Boolean = false,
    val showLeave: Boolean = false,
)

/** One instance per SOS entry (scoped to the graph): the draft, the sheets, and leaving. Dies with the graph. */
class SosFlowViewModel(
    private val prefs: PreferencesRepository,
    private val letters: UnsentLettersRepository,
    private val urges: UrgesRepository,
    private val nav: NavigationManager,
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val _state = MutableStateFlow(prefs.unsentDraft().let { d -> SosFlowState(draft = d?.text.orEmpty(), restoredAt = d?.savedAt) })
    val state = _state.asStateFlow()

    /** Autosaves on every change; survives leaving SOS and closing the app. */
    fun setDraft(text: String) { _state.update { it.copy(draft = text) }; prefs.setUnsentDraft(Draft(text, now())) }
    fun startFresh() { _state.update { it.copy(draft = "", restoredAt = null) }; prefs.setUnsentDraft(null) }

    fun keepLetter() = viewModelScope.launch {
        val text = _state.value.draft.trim()
        if (text.isEmpty()) return@launch
        letters.keep(text)
        urges.logHeld("letter")
        prefs.setUnsentDraft(null)
        _state.update { it.copy(draft = "", restoredAt = null, lastKeptText = text) }
        nav.navigate(SosRoute.Kept(fromReasons = false))
    }

    fun leaveFromReasons() = viewModelScope.launch { urges.logHeld("reasons"); nav.navigate(SosRoute.Kept(fromReasons = true)) }

    /** ✕ on Pause / back out of the graph: reassure if a draft exists ("Your letter is safe"), otherwise leave. */
    fun requestLeave() { if (_state.value.draft.isNotBlank()) _state.update { it.copy(showLeave = true) } else leave() }
    fun leave() { _state.update { it.copy(showLeave = false, showHuman = false) }; nav.popToShell() }
    fun keepWriting() { _state.update { it.copy(showLeave = false) }; nav.navigate(SosRoute.Vault) }
    fun dismissLeave() = _state.update { it.copy(showLeave = false) }
    fun openHuman() = _state.update { it.copy(showHuman = true) }
    fun dismissHuman() = _state.update { it.copy(showHuman = false) }
    fun openSafety() { dismissHuman(); nav.navigate(Route.Safety) }
    fun go(route: SosRoute) = nav.navigate(route)
    fun back() = nav.goBack()
}
