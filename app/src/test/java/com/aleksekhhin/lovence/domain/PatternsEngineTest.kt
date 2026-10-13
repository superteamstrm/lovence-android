package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.checkin.CheckIn
import com.aleksekhhin.lovence.domain.journal.JournalEntry
import com.aleksekhhin.lovence.domain.nocontact.DayKind
import com.aleksekhhin.lovence.domain.nocontact.NoContactState
import com.aleksekhhin.lovence.domain.patterns.PatternsEngine
import com.aleksekhhin.lovence.domain.patterns.PatternsInput
import com.aleksekhhin.lovence.domain.patterns.PatternsRange
import com.aleksekhhin.lovence.domain.patterns.Suggestion
import com.aleksekhhin.lovence.domain.patterns.Trend
import com.aleksekhhin.lovence.domain.sos.Letter
import com.aleksekhhin.lovence.domain.sos.Urge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Locale

class PatternsEngineTest {
    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 10, 7).toEpochDay()
    private fun at(dayOffset: Int, hour: Int) = LocalDate.ofEpochDay(today + dayOffset).atTime(LocalTime.of(hour, 0)).toInstant(zone).toEpochMilli()
    private fun nc(setUp: Boolean = false, kinds: Map<Long, DayKind> = emptyMap()) = NoContactState(setUp, if (setUp) today - 6 else null, emptySet(), today, emptyList(), 0, 0, 0, 0, 0, emptyMap(), kinds)
    private fun entry(id: Long, atMillis: Long, distortion: String, before: Int = 8, after: Int = 4) = JournalEntry(id, atMillis, "s", "thought $id", emptyList(), before, after, distortion, "r")
    private fun build(input: PatternsInput, range: PatternsRange = PatternsRange.Week) = PatternsEngine.build(range, input, today, zone, Locale.ENGLISH)

    @Test fun `empty input is empty report with check-in suggestion`() {
        val r = build(PatternsInput(emptyList(), emptyList(), emptyList(), emptyList(), nc()))
        assertFalse(r.hasData); assertEquals(7, r.rangeDays); assertNull(r.peakHour); assertEquals(Suggestion.CheckIn, r.suggestion)
        assertEquals(7, r.mood.size); assertTrue(r.mood.all { it.level == null }); assertEquals(Trend.Unknown, r.trend)
    }

    @Test fun `late urges set the peak, the breathe suggestion and the late story`() {
        val urges = listOf(Urge(1, at(0, 22), "sos"), Urge(2, at(-1, 23), "sos"), Urge(3, at(-2, 22), "sos"), Urge(4, at(-3, 9), "sos"))
        val r = build(PatternsInput(emptyList(), emptyList(), urges, emptyList(), nc()))
        assertEquals(22, r.peakHour); assertEquals(Suggestion.BreatheBefore(22), r.suggestion)
        assertEquals(4, r.sosCount); assertTrue(r.sosMostlyLate); assertEquals(4, r.kept.urgesHeld); assertEquals(4, r.totalMoments)
    }

    @Test fun `thoughts group by distortion and ease only when every reframe helped`() {
        val entries = listOf(entry(1, at(0, 20), "Mind reading"), entry(2, at(-1, 9), "Mind reading"), entry(3, at(-2, 14), "Catastrophising", 5, 7))
        val r = build(PatternsInput(emptyList(), entries, emptyList(), emptyList(), nc()))
        assertEquals(listOf("Mind reading", "Catastrophising"), r.thoughts.map { it.distortion })
        assertEquals("thought 1", r.thoughts[0].latestThought); assertTrue(r.thoughts[0].easedEachTime); assertFalse(r.thoughts[1].easedEachTime)
        assertEquals(Suggestion.Journal("Mind reading"), r.suggestion)   // 3 moments in 3 distant hours → no 2-hour window with ≥ 2
    }

    @Test fun `mood trend compares halves and hard days are sad or tired`() {
        val moods = (0..6).map { CheckIn(today - 6 + it, if (it < 3) "Sad" else "Hopeful") }
        val r = build(PatternsInput(moods, emptyList(), emptyList(), emptyList(), nc()))
        assertEquals(Trend.Up, r.trend); assertTrue(r.hadHardDays); assertEquals(7, r.checkInDays)
        assertEquals(listOf(0, 0, 0, 4, 4, 4, 4), r.mood.map { it.level }); assertEquals("Thu", r.mood.first().label)
    }

    @Test fun `space kept counts free days, logged urges once and letters in range`() {
        val kinds = (today - 6..today).associateWith { DayKind.Free } + mapOf(today - 1 to DayKind.Urge, today - 2 to DayKind.Contact)
        val urges = listOf(Urge(1, at(-1, 21), "sos"))   // same day as the logged urge → not double counted
        val letters = listOf(Letter(1, "x", at(0, 10)), Letter(2, "y", at(-20, 10)))
        val r = build(PatternsInput(emptyList(), emptyList(), urges, letters, nc(true, kinds)))
        assertEquals(6, r.kept.contactFreeDays); assertEquals(7, r.kept.daysCounted); assertEquals(1, r.kept.urgesHeld); assertEquals(1, r.kept.lettersKept)
        val month = build(PatternsInput(emptyList(), emptyList(), urges, letters, nc(true, kinds)), PatternsRange.Month)
        assertEquals(30, month.rangeDays); assertEquals(2, month.kept.lettersKept); assertEquals(6, month.mood.size)   // 30 days in 5-day stretches, like iOS
    }

    @Test fun `all range starts at the earliest thing logged`() {
        val input = PatternsInput(listOf(CheckIn(today - 40, "Calm")), emptyList(), emptyList(), emptyList(), nc())
        assertEquals(today - 40, PatternsEngine.earliestDay(input, today, zone))
        assertEquals(41, build(input, PatternsRange.All).rangeDays)
    }

    @Test fun `peak prefers the later hour on a tie and the busier neighbour`() {
        assertEquals(22, PatternsEngine.peak(List(24) { if (it == 22 || it == 8) 2 else 0 }))
        assertEquals(21, PatternsEngine.peak(List(24) { when (it) { 22 -> 3; 21 -> 2; 23 -> 1; else -> 0 } }))
        assertNull(PatternsEngine.peak(List(24) { 0 }))
    }
}
