package com.aleksekhhin.lovence.modules.sos.reasons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.sos.Reason
import com.aleksekhhin.lovence.domain.sos.ReasonsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ReasonsState {
    data object Loading : ReasonsState
    data object Empty : ReasonsState
    data class Content(val reasons: List<Reason>) : ReasonsState
}

class ReasonsViewModel(private val repo: ReasonsRepository) : ViewModel() {
    val state: StateFlow<ReasonsState> = repo.reasons.map { if (it.isEmpty()) ReasonsState.Empty else ReasonsState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReasonsState.Loading)
    val adding = MutableStateFlow(false)
    val text = MutableStateFlow("")

    fun openAdd() { text.value = ""; adding.value = true }
    fun cancelAdd() { adding.value = false }
    fun save() = viewModelScope.launch {
        val t = text.value.trim()
        if (t.isEmpty()) return@launch
        repo.add(t)
        adding.value = false
    }
}
