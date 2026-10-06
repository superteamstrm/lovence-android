package com.aleksekhhin.lovence.modules.sos.letters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.sos.Letter
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface LettersState {
    data object Loading : LettersState
    data object Empty : LettersState
    data class Content(val letters: List<Letter>) : LettersState
}

class LettersViewModel(private val repo: UnsentLettersRepository) : ViewModel() {
    private val editing = MutableStateFlow(false)
    val isEditing = editing.asStateFlow()
    val open = MutableStateFlow<Letter?>(null)
    val state: StateFlow<LettersState> = repo.letters.map { if (it.isEmpty()) LettersState.Empty else LettersState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LettersState.Loading)

    fun toggleEdit() = editing.update { !it }
    fun delete(id: Long) = viewModelScope.launch { repo.delete(id) }
}
