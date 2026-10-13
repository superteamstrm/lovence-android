package com.aleksekhhin.lovence.modules.nocontact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactState
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoContactViewModel(private val repo: NoContactRepository, private val nav: NavigationManager) : ViewModel() {
    val state: StateFlow<NoContactState?> = repo.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    /** Neutral logs that open the SOS tools (PRD R-07). */
    fun hadContact() = viewModelScope.launch { repo.logContact(); nav.restartSos() }
    fun hadUrge() = viewModelScope.launch { repo.logUrge(); nav.restartSos() }
    fun setUp(startDay: Long, rule: Set<Int>) { repo.setUp(startDay, rule); nav.goBack() }
    fun setRule(rule: Set<Int>) { repo.setRule(rule); nav.goBack() }
    /** In-place edit on the No Contact screen: no navigation, the counter re-reads the rule. */
    fun toggleRule(current: Set<Int>, i: Int) = repo.setRule(if (i in current) current - i else current + i)
    fun openSetup() = nav.navigate(Route.NoContactSetup)
    fun openMilestones() = nav.navigate(Route.Milestones)
    fun back() = nav.goBack()
}
