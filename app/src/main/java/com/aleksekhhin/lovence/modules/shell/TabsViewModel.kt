package com.aleksekhhin.lovence.modules.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.checkin.CheckIn
import com.aleksekhhin.lovence.domain.checkin.CheckInRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactState
import com.aleksekhhin.lovence.ui.components.Mood
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** State the three tabs share: today's mood check-in, the week of check-ins and the No Contact counter. */
class TabsViewModel(private val checkIns: CheckInRepository, noContact: NoContactRepository) : ViewModel() {
    val week: StateFlow<List<CheckIn?>> = checkIns.all.map { checkIns.week(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), List(7) { null })
    val mood: StateFlow<Mood?> = checkIns.all.map { l -> l.firstOrNull { it.epochDay == LocalDate.now().toEpochDay() }?.let { runCatching { Mood.valueOf(it.mood) }.getOrNull() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val noContact: StateFlow<NoContactState?> = noContact.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun setMood(m: Mood?) = viewModelScope.launch { checkIns.set(m?.name) }
}
