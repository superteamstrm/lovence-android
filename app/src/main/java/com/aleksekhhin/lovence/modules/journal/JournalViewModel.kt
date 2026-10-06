package com.aleksekhhin.lovence.modules.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.ai.CoachService
import com.aleksekhhin.lovence.domain.ai.NamedPattern
import com.aleksekhhin.lovence.domain.journal.JournalEntry
import com.aleksekhhin.lovence.domain.journal.JournalRepository
import com.aleksekhhin.lovence.domain.journal.NewEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(private val repo: JournalRepository, private val coach: CoachService) : ViewModel() {
    /** null = the coach has not answered yet (spinner on the Reframe step). */
    val pattern = kotlinx.coroutines.flow.MutableStateFlow<NamedPattern?>(null)
    private var asked: String? = null
    /** Asked once per thought text; re-asked only if the thought changed. */
    fun askCoach(situation: String, thought: String, feelings: List<String>) {
        if (asked == thought) return
        asked = thought; pattern.value = null
        viewModelScope.launch { pattern.value = coach.namePattern(situation, thought, feelings) }
    }
    /** null = loading; empty list = the 12a empty state. */
    val entries: StateFlow<List<JournalEntry>?> = repo.entries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun save(e: NewEntry) = viewModelScope.launch { repo.add(e) }
    fun delete(id: Long) = viewModelScope.launch { repo.delete(id) }
}
