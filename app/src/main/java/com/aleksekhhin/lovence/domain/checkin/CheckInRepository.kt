package com.aleksekhhin.lovence.domain.checkin

import com.aleksekhhin.lovence.data.dao.CheckInDao
import com.aleksekhhin.lovence.data.entity.CheckInEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate

data class CheckIn(val epochDay: Long, val mood: String)

/** Mood by day; powers the Home chip, the Profile bars and the Patterns mood line. */
interface CheckInRepository {
    val all: Flow<List<CheckIn>>
    suspend fun set(mood: String?)
    /** Last 7 days ending today, oldest first; null where no check-in. */
    fun week(list: List<CheckIn>): List<CheckIn?>
}

class CheckInRepositoryImpl(private val dao: CheckInDao, private val clock: Clock = Clock.systemDefaultZone()) : CheckInRepository {
    private fun today() = LocalDate.now(clock).toEpochDay()
    override val all = dao.all().map { l -> l.map { CheckIn(it.epochDay, it.mood) } }
    override suspend fun set(mood: String?) { if (mood == null) dao.delete(today()) else dao.upsert(CheckInEntity(today(), mood, clock.millis())) }
    override fun week(list: List<CheckIn>): List<CheckIn?> { val t = today(); val byDay = list.associateBy { it.epochDay }; return (t - 6..t).map { byDay[it] } }
}

/** Valence 0 (sad) … 4 (hopeful), the order of the Home faces reversed. */
fun moodLevel(mood: String): Int = when (mood) { "Sad" -> 0; "Tired" -> 1; "Uncertain" -> 2; "Calm" -> 3; "Hopeful" -> 4; else -> 2 }
