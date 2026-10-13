package com.aleksekhhin.lovence.domain.patterns

import com.aleksekhhin.lovence.domain.checkin.CheckIn
import com.aleksekhhin.lovence.domain.checkin.CheckInRepository
import com.aleksekhhin.lovence.domain.checkin.moodLevel
import com.aleksekhhin.lovence.domain.journal.JournalEntry
import com.aleksekhhin.lovence.domain.journal.JournalRepository
import com.aleksekhhin.lovence.domain.nocontact.DayKind
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepository
import com.aleksekhhin.lovence.domain.nocontact.NoContactState
import com.aleksekhhin.lovence.domain.sos.Letter
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import com.aleksekhhin.lovence.domain.sos.Urge
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The Patterns report, worked out on the device from what the user logged (port of iOS `RDPatternsReport`):
 * Home check-ins, journal entries, SOS urges held, kept letters and the No Contact log.
 * Every number is really there; a section with nothing to say is left out by the screen.
 */
enum class PatternsRange { Week, Month, All }
enum class Trend { Up, Down, Even, Unknown }

data class MoodPoint(val label: String, val level: Int?)
data class ThoughtBack(val distortion: String, val latestThought: String, val count: Int, val easedEachTime: Boolean)
data class SpaceKept(val contactFreeDays: Int?, val daysCounted: Int, val urgesHeld: Int, val lettersKept: Int)
sealed interface Suggestion {
    data class BreatheBefore(val hour: Int) : Suggestion
    data class Journal(val distortion: String) : Suggestion
    data object CheckIn : Suggestion
}

data class PatternsReport(
    val range: PatternsRange,
    val startDay: Long,
    val endDay: Long,
    val rangeDays: Int,
    /** SOS urges + journal entries per hour of day, 0..23. */
    val hours: List<Int>,
    /** First hour of the busiest two-hour window. */
    val peakHour: Int?,
    val mood: List<MoodPoint>,
    val checkInDays: Int,
    val hadHardDays: Boolean,
    val trend: Trend,
    val sosCount: Int,
    val sosMostlyLate: Boolean,
    val thoughts: List<ThoughtBack>,
    val kept: SpaceKept,
    val suggestion: Suggestion,
) {
    val totalMoments: Int get() = hours.sum()
    val hasData: Boolean get() = totalMoments > 0 || checkInDays > 0
}

data class PatternsInput(
    val checkIns: List<CheckIn>,
    val entries: List<JournalEntry>,
    val urges: List<Urge>,
    val letters: List<Letter>,
    val noContact: NoContactState,
)

object PatternsEngine {
    fun earliestDay(input: PatternsInput, today: Long, zone: ZoneId): Long {
        fun dayOf(at: Long) = Instant.ofEpochMilli(at).atZone(zone).toLocalDate().toEpochDay()
        val days = input.checkIns.map { it.epochDay } + input.entries.map { dayOf(it.createdAt) } + input.urges.map { dayOf(it.heldAt) } + listOfNotNull(input.noContact.startDay)
        return minOf(days.minOrNull() ?: today, today)
    }

    fun build(range: PatternsRange, input: PatternsInput, today: Long, zone: ZoneId, locale: Locale = Locale.getDefault()): PatternsReport {
        fun dayOf(at: Long) = Instant.ofEpochMilli(at).atZone(zone).toLocalDate().toEpochDay()
        fun hourOf(at: Long) = Instant.ofEpochMilli(at).atZone(zone).hour
        val start = when (range) { PatternsRange.Week -> today - 6; PatternsRange.Month -> today - 29; PatternsRange.All -> earliestDay(input, today, zone) }
        val rangeDays = (today - start + 1).toInt()
        val inRange = { at: Long -> dayOf(at) in start..today }

        val moods = input.checkIns.filter { it.epochDay in start..today }
        val entries = input.entries.filter { inRange(it.createdAt) }
        val urges = input.urges.filter { inRange(it.heldAt) }

        // When it hits
        val hours = MutableList(24) { 0 }
        (urges.map { it.heldAt } + entries.map { it.createdAt }).forEach { hours[hourOf(it)]++ }
        val peakHour = peak(hours)

        // How the heart felt
        val points = moodPoints(moods, start, rangeDays, zone, locale)
        val hadHardDays = moods.any { moodLevel(it.mood) <= 1 }
        val trend = moodTrend(moods)

        // Thoughts that came back
        val thoughts = entries.filter { it.distortion.isNotBlank() }.groupBy { it.distortion }.map { (d, group) ->
            val latest = group.maxBy { it.createdAt }
            ThoughtBack(d, latest.thought, group.size, group.size > 1 && group.all { it.strengthAfter < it.strengthBefore })
        }.sortedByDescending { it.count }

        // Space kept
        val ncDays = input.noContact.countedKinds.filterKeys { it in start..today }
        val sosUrgeDays = urges.map { dayOf(it.heldAt) }.toSet()
        val loggedUrgeDays = ncDays.count { (day, kind) -> kind == DayKind.Urge && day !in sosUrgeDays }
        val kept = SpaceKept(
            contactFreeDays = if (input.noContact.isSetUp) ncDays.values.count { it == DayKind.Free || it == DayKind.Urge } else null,
            daysCounted = ncDays.size,
            urgesHeld = urges.size + loggedUrgeDays,
            lettersKept = input.letters.count { inRange(it.createdAt) },
        )

        val top = thoughts.firstOrNull()
        val suggestion = when {
            peakHour != null && hours[peakHour] + hours[(peakHour + 1) % 24] >= 2 -> Suggestion.BreatheBefore(peakHour)
            top != null && top.count > 1 -> Suggestion.Journal(top.distortion)
            else -> Suggestion.CheckIn
        }
        val late = urges.count { hourOf(it.heldAt).let { h -> h >= 22 || h < 5 } }
        return PatternsReport(
            range = range, startDay = start, endDay = today, rangeDays = rangeDays, hours = hours, peakHour = peakHour,
            mood = points, checkInDays = moods.map { it.epochDay }.toSet().size, hadHardDays = hadHardDays, trend = trend,
            sosCount = urges.size, sosMostlyLate = late * 2 > urges.size, thoughts = thoughts.take(3), kept = kept, suggestion = suggestion,
        )
    }

    /** Busiest hour (the later one on a tie — evenings are when it usually hits) plus whichever neighbour had more. */
    internal fun peak(hours: List<Int>): Int? {
        val max = hours.max()
        if (max == 0) return null
        val busiest = hours.indexOfLast { it == max }
        val before = (busiest + 23) % 24
        return if (hours[before] > hours[(busiest + 1) % 24]) before else busiest
    }

    /** At most seven points: days for a week, then even stretches of the range. */
    private fun moodPoints(moods: List<CheckIn>, start: Long, rangeDays: Int, zone: ZoneId, locale: Locale): List<MoodPoint> {
        val buckets = minOf(7, rangeDays)
        val span = ((rangeDays.toDouble() / buckets) + 0.999999).toInt().coerceAtLeast(1)
        val fmt = DateTimeFormatter.ofPattern(if (span == 1) "EEE" else "d MMM", locale)
        return (0 until buckets).mapNotNull { i ->
            val from = start + i * span
            if (from > start + rangeDays - 1) return@mapNotNull null
            val levels = moods.filter { it.epochDay in from until from + span }.map { moodLevel(it.mood) }
            MoodPoint(LocalDate.ofEpochDay(from).format(fmt), if (levels.isEmpty()) null else levels.average().roundToInt().coerceIn(0, 4))
        }
    }

    /** Compares the first and second half of the check-ins. */
    private fun moodTrend(moods: List<CheckIn>): Trend {
        val v = moods.sortedBy { it.epochDay }.map { moodLevel(it.mood).toDouble() }
        if (v.size < 4) return Trend.Unknown
        val half = v.size / 2
        val first = v.take(half).average(); val second = v.drop(half).average()
        return when { second - first >= 0.5 -> Trend.Up; first - second >= 0.5 -> Trend.Down; else -> Trend.Even }
    }
}

class PatternsReportBuilder(
    checkIns: CheckInRepository, journal: JournalRepository, urges: UrgesRepository, letters: UnsentLettersRepository, noContact: NoContactRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    private val input: Flow<PatternsInput> = combine(checkIns.all, journal.entries, urges.urges, letters.letters, noContact.state) { c, e, u, l, n -> PatternsInput(c, e, u, l, n) }
    fun report(range: PatternsRange): Flow<PatternsReport> = input.map { PatternsEngine.build(range, it, LocalDate.now(clock).toEpochDay(), clock.zone) }
    fun earliestDay(): Flow<Long> = input.map { PatternsEngine.earliestDay(it, LocalDate.now(clock).toEpochDay(), clock.zone) }
}
