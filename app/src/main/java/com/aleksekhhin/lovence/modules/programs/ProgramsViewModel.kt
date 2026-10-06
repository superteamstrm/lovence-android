package com.aleksekhhin.lovence.modules.programs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.domain.programs.ProgramProgress
import com.aleksekhhin.lovence.domain.programs.ProgramsRepository
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProgramsViewModel(private val repo: ProgramsRepository, private val nav: NavigationManager) : ViewModel() {
    val progress: StateFlow<List<ProgramProgress>?> = repo.progress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun start(id: String) = viewModelScope.launch { repo.start(id) }
    fun pause(id: String) = viewModelScope.launch { repo.pause(id) }
    fun resume(id: String) = viewModelScope.launch { repo.resume(id) }
    fun done(id: String, unit: Int) = viewModelScope.launch { repo.markDone(id, unit) }
    fun skip(id: String, unit: Int) = viewModelScope.launch { repo.markSkipped(id, unit) }
    fun open(id: String, isCourse: Boolean) = nav.navigate(if (isCourse) Route.Course(id) else Route.ProgramDay(id))
    fun back() = nav.goBack()
    fun navigate(r: Any) = nav.navigate(r)
}
