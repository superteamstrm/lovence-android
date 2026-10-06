package com.aleksekhhin.lovence.domain.programs

import com.aleksekhhin.lovence.data.dao.ProgramDao
import com.aleksekhhin.lovence.data.entity.ProgramProgressEntity
import com.aleksekhhin.lovence.data.entity.ProgramStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

enum class UnitStatus { Done, Skipped }
enum class ProgramStatus { Active, Paused }

data class ProgramProgress(
    val program: Program, val status: ProgramStatus, val startedAt: Long, val units: Map<Int, UnitStatus>, val today: Long,
) {
    val doneCount get() = units.values.count { it == UnitStatus.Done }
    val skippedCount get() = units.values.count { it == UnitStatus.Skipped }
    /** Daily programs: the calendar day since start (1-based, capped). Courses: next unit not done. */
    val currentUnit: Int get() = when (program.kind) {
        ProgramKind.Daily -> (today - Instant.ofEpochMilli(startedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay() + 1).toInt().coerceIn(1, program.units.size)
        ProgramKind.Course -> (program.units.indices.firstOrNull { (it + 1) !in units } ?: program.units.lastIndex) + 1
    }
    val todayDone get() = units[currentUnit] == UnitStatus.Done
    val fraction get() = if (program.kind == ProgramKind.Daily) (currentUnit - 1).toFloat() / program.units.size else doneCount.toFloat() / program.units.size
    val unit get() = program.units[currentUnit - 1]
}

interface ProgramsRepository {
    val progress: Flow<List<ProgramProgress>>
    suspend fun start(id: String)
    suspend fun pause(id: String)
    suspend fun resume(id: String)
    suspend fun markDone(id: String, unit: Int)
    suspend fun markSkipped(id: String, unit: Int)
}

class ProgramsRepositoryImpl(private val dao: ProgramDao, private val clock: Clock = Clock.systemDefaultZone()) : ProgramsRepository {
    override val progress: Flow<List<ProgramProgress>> = combine(dao.states(), dao.progress()) { states, prog ->
        val today = LocalDate.now(clock).toEpochDay()
        states.mapNotNull { st ->
            val p = ProgramCatalog.byId(st.programId) ?: return@mapNotNull null
            ProgramProgress(p, ProgramStatus.valueOf(st.status), st.startedAt, prog.filter { it.programId == st.programId }.associate { it.unit to UnitStatus.valueOf(it.status) }, today)
        }.sortedBy { it.startedAt }
    }
    override suspend fun start(id: String) { dao.upsert(ProgramStateEntity(id, ProgramStatus.Active.name, clock.millis(), clock.millis())) }
    override suspend fun pause(id: String) { setStatus(id, ProgramStatus.Paused) }
    override suspend fun resume(id: String) { setStatus(id, ProgramStatus.Active) }
    private suspend fun setStatus(id: String, s: ProgramStatus) { dao.upsert(ProgramStateEntity(id, s.name, startedAtOf(id), clock.millis())) }
    private suspend fun startedAtOf(id: String): Long = dao.states().first().firstOrNull { it.programId == id }?.startedAt ?: clock.millis()
    override suspend fun markDone(id: String, unit: Int) { dao.upsert(ProgramProgressEntity(id, unit, UnitStatus.Done.name, clock.millis())) }
    override suspend fun markSkipped(id: String, unit: Int) { dao.upsert(ProgramProgressEntity(id, unit, UnitStatus.Skipped.name, clock.millis())) }
}
