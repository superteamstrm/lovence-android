package com.aleksekhhin.lovence.domain.nocontact

import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.data.dao.NoContactLogDao
import com.aleksekhhin.lovence.data.entity.NoContactLogEntity
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

enum class DayKind { Free, Urge, Contact, NotCounted }

data class Milestone(val tier: Int, val days: Int)

/** PRD R-07: cumulative, never a streak. Milestones count on the total. */
val MILESTONE_DAYS = listOf(1, 7, 14, 30, 45, 60, 90, 180, 365)

data class NoContactState(
    val isSetUp: Boolean,
    val startDay: Long?,
    val rule: Set<Int>,
    val today: Long,
    /** Last 30 days, oldest first. */
    val last30: List<DayKind>,
    val freeLast30: Int,
    val freeTotal: Int,
    val urgesHeldTotal: Int,
    val contactsTotal: Int,
    val longestRun: Int,
    val earnedTiers: Map<Int, Long>,   // tier → epoch day it was earned
    /** Every counted day (start..today) → its kind; Patterns reads a date range out of it. */
    val countedKinds: Map<Long, DayKind> = emptyMap(),
) {
    val nextMilestone: Milestone? get() = MILESTONE_DAYS.indexOfFirst { it > freeTotal }.takeIf { it >= 0 }?.let { Milestone(it + 1, MILESTONE_DAYS[it]) }
    val toNext: Int get() = (nextMilestone?.days ?: freeTotal) - freeTotal
}

interface NoContactRepository {
    val state: Flow<NoContactState>
    fun setUp(startDay: Long, rule: Set<Int>)
    fun setRule(rule: Set<Int>)
    suspend fun logContact()
    suspend fun logUrge()
}

class NoContactRepositoryImpl(
    private val dao: NoContactLogDao,
    private val prefs: PreferencesRepository,
    urges: UrgesRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : NoContactRepository {
    private val settings = MutableStateFlow(prefs.noContactStartDay() to prefs.contactRule())
    private fun today() = LocalDate.now(clock).toEpochDay()
    private fun dayOf(at: Long) = Instant.ofEpochMilli(at).atZone(clock.zone).toLocalDate().toEpochDay()

    override val state: Flow<NoContactState> = combine(dao.all(), urges.urges, settings) { log, sosUrges, (start, rule) ->
        val today = today()
        val contactDays = log.filter { it.kind == "contact" }.map { it.epochDay }.toSet()
        val urgeDays = (log.filter { it.kind == "urge" }.map { it.epochDay } + sosUrges.map { dayOf(it.heldAt) }).toSet()
        fun kind(d: Long): DayKind = when {
            start == null || d < start || d > today -> DayKind.NotCounted
            d in contactDays -> DayKind.Contact
            d in urgeDays -> DayKind.Urge
            else -> DayKind.Free
        }
        val last30 = (today - 29..today).map(::kind)
        val counted = if (start == null) emptyList() else (start..today).map { it to kind(it) }
        val freeDays = counted.filter { it.second != DayKind.Contact }.map { it.first }
        var run = 0; var longest = 0
        counted.forEach { (_, k) -> if (k == DayKind.Contact) run = 0 else { run++; longest = maxOf(longest, run) } }
        val earned = MILESTONE_DAYS.mapIndexedNotNull { i, need -> freeDays.getOrNull(need - 1)?.let { (i + 1) to it } }.toMap()
        NoContactState(
            isSetUp = start != null, startDay = start, rule = rule, today = today, last30 = last30,
            freeLast30 = last30.count { it == DayKind.Free || it == DayKind.Urge }, freeTotal = freeDays.size,
            urgesHeldTotal = counted.count { it.second == DayKind.Urge }, contactsTotal = counted.count { it.second == DayKind.Contact },
            longestRun = longest, earnedTiers = earned, countedKinds = counted.toMap(),
        )
    }

    override fun setUp(startDay: Long, rule: Set<Int>) { prefs.setNoContactStartDay(startDay); prefs.setContactRule(rule); settings.value = startDay to rule }
    override fun setRule(rule: Set<Int>) { prefs.setContactRule(rule); settings.value = settings.value.first to rule }
    override suspend fun logContact() { dao.insert(NoContactLogEntity(epochDay = today(), kind = "contact", at = clock.millis())) }
    override suspend fun logUrge() { dao.insert(NoContactLogEntity(epochDay = today(), kind = "urge", at = clock.millis())) }
}
