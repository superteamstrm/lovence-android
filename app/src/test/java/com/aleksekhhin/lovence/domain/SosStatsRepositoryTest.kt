package com.aleksekhhin.lovence.domain

import app.cash.turbine.test
import com.aleksekhhin.lovence.domain.sos.Urge
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import com.aleksekhhin.lovence.domain.stats.SosStatsRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.ZoneId
import java.time.ZonedDateTime

class SosStatsRepositoryTest {
    private val zone = ZoneId.of("UTC")
    private val now = ZonedDateTime.of(2026, 10, 2, 1, 0, 0, 0, zone) // Friday 01:00; week starts Mon 28 Sep
    private fun at(day: Int, hour: Int) = ZonedDateTime.of(2026, 9, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()
    private val fakeUrges = object : UrgesRepository {
        override val urges: Flow<List<Urge>> = MutableStateFlow(listOf(Urge(1, at(28, 23), "letter"), Urge(2, at(30, 22), "reasons"), Urge(3, at(27, 23), "letter")))
        override suspend fun logHeld(source: String) = Unit
    }

    @Test fun `urges held this week counts from Monday`() = runTest {
        val nc = object : com.aleksekhhin.lovence.domain.nocontact.NoContactRepository {
            override val state: Flow<com.aleksekhhin.lovence.domain.nocontact.NoContactState> = MutableStateFlow(com.aleksekhhin.lovence.domain.nocontact.NoContactState(true, 0, emptySet(), 0, emptyList(), 0, 12, 0, 0, 0, emptyMap()))
            override fun setUp(startDay: Long, rule: Set<Int>) = Unit; override fun setRule(rule: Set<Int>) = Unit
            override suspend fun logContact() = Unit; override suspend fun logUrge() = Unit
        }
        val repo = SosStatsRepositoryImpl(fakeUrges, nc, clock = Clock.fixed(now.toInstant(), zone))
        repo.stats.test {
            val s = awaitItem()
            assertEquals(2, s.urgesHeldThisWeek)
            assertEquals(12, s.daysOfNoContact)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
