package com.aleksekhhin.lovence.modules.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.programs.Program
import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.programs.ProgramsRepository
import com.aleksekhhin.lovence.domain.programs.UnitStatus
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Which courses the screen lists (iOS CoursesListKind). */
enum class CoursesKind { All, Taken, Saved }

/** One row: the course plus how far through it the user is. */
data class CourseRow(val program: Program, val done: Int, val total: Int) {
    val isFinished get() = total > 0 && done >= total
}

/**
 * The course list behind "See all" / "See more" and the two Profile rows (iOS RDCoursesList).
 * Taken = any step finished; Saved = bookmarked on the course screen; All = the whole catalogue.
 */
class CoursesListViewModel(
    kindName: String,
    repo: ProgramsRepository,
    private val prefs: PreferencesRepository,
    private val nav: NavigationManager,
) : ViewModel() {
    val kind = runCatching { CoursesKind.valueOf(kindName) }.getOrDefault(CoursesKind.All)
    private val saved = MutableStateFlow(prefs.savedCourses())

    val rows = combine(repo.progress, saved) { progress, savedIds ->
        val courses = ProgramCatalog.courses
        val picked = when (kind) {
            CoursesKind.All -> courses
            CoursesKind.Saved -> courses.filter { it.id in savedIds }
            CoursesKind.Taken -> courses.filter { c -> progress.any { it.program.id == c.id && it.doneCount > 0 } }
        }
        picked.map { c ->
            val p = progress.firstOrNull { it.program.id == c.id }
            CourseRow(c, p?.units?.count { it.value == UnitStatus.Done } ?: 0, c.units.size)
        }
    }.map { it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refresh() { saved.value = prefs.savedCourses() }
    fun open(id: String) = nav.navigate(Route.Course(id))
    fun browse() = nav.navigate(Route.CoursesList(CoursesKind.All.name))
    fun back() = nav.goBack()
}
