package com.aleksekhhin.lovence.domain

import app.cash.turbine.test
import com.aleksekhhin.lovence.data.Draft
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.data.dao.NoContactLogDao
import com.aleksekhhin.lovence.data.entity.NoContactLogEntity
import com.aleksekhhin.lovence.domain.nocontact.DayKind
import com.aleksekhhin.lovence.domain.nocontact.NoContactRepositoryImpl
import com.aleksekhhin.lovence.domain.sos.Urge
import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

class NoContactRepositoryTest {
    private val zone = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 10, 2)
    private val clock = Clock.fixed(today.atStartOfDay(zone).toInstant(), zone)
    private val day = { d: Int -> today.toEpochDay() - d }   // d days ago

    private class FakePrefs(var start: Long?, var rule: Set<Int> = setOf(0, 1, 2)) : PreferencesRepository {
        override fun hasSeenWelcome() = true; override fun setHasSeenWelcome(value: Boolean) = Unit
        override fun firstLaunchAt() = 0L; override fun unsentDraft(): Draft? = null; override fun setUnsentDraft(draft: Draft?) = Unit
        override fun noContactStartDay() = start; override fun setNoContactStartDay(day: Long?) { start = day }
        override fun contactRule() = rule; override fun setContactRule(rule: Set<Int>) { this.rule = rule }
        override fun savedCourses(): Set<String> = emptySet(); override fun toggleSavedCourse(id: String) = false
        override fun moodToday(today: Long): String? = null; override fun setMoodToday(today: Long, mood: String?) = Unit
        override fun notificationFlag(key: String, default: Boolean) = default; override fun setNotificationFlag(key: String, value: Boolean) = Unit; override fun quietFrom() = 22; override fun quietUntil() = 8; override fun setQuietHours(from: Int, until: Int) = Unit; override fun nudgeDay() = -1L; override fun setNudgeDay(epochDay: Long) = Unit; override fun hasFinishedOnboarding() = true; override fun setHasFinishedOnboarding(value: Boolean) = Unit; override fun getOrCreateStableUserId(androidId: String?) = "test"; override fun webFunnelUserId(): String? = null; override fun webFunnelEmail(): String? = null; override fun setWebFunnelIdentity(userId: String, email: String?) = Unit; override fun clearWebFunnelIdentity() = Unit; override fun deletedWebFunnelUserId(): String? = null; override fun setDeletedWebFunnelUserId(id: String?) = Unit; override fun clarityJson(): String? = null; override fun setClarityJson(value: String) = Unit; override fun profileJson(): String? = null; override fun setProfileJson(value: String) = Unit
        override fun clearAll() = Unit
        override fun clarityDay1Line(): Pair<String, Long>? = null; override fun setClarityDay1Line(text: String) = Unit
    }
    private val log = MutableStateFlow(listOf(NoContactLogEntity(1, day(3), "contact", 0), NoContactLogEntity(2, day(1), "urge", 0)))
    private val dao = object : NoContactLogDao {
        override fun all(): Flow<List<NoContactLogEntity>> = log
        override suspend fun insert(e: NoContactLogEntity) = 0L
        override suspend fun clear() = Unit
    }
    private val urges = object : UrgesRepository { override val urges: Flow<List<Urge>> = MutableStateFlow(emptyList()); override suspend fun logHeld(source: String) = Unit }

    @Test fun `counts cumulatively, a contact pauses the count for a day and never resets it`() = runTest {
        val repo = NoContactRepositoryImpl(dao, FakePrefs(day(9)), urges, clock)   // 10 counted days
        repo.state.test {
            val s = awaitItem()
            assertEquals(9, s.freeTotal)                        // 10 days minus the one contact
            assertEquals(1, s.contactsTotal); assertEquals(1, s.urgesHeldTotal)
            assertEquals(DayKind.Contact, s.last30[29 - 3]); assertEquals(DayKind.Urge, s.last30[29 - 1]); assertEquals(DayKind.NotCounted, s.last30[0])
            assertEquals(6, s.longestRun)                       // after the contact 3 days ago: days 2,1,0 → 3; before it: days 9..4 → 6
            assertEquals(setOf(1, 2), s.earnedTiers.keys)       // 1 day and 7 days earned, 14 not yet
            assertEquals(5, s.toNext)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun `not set up means nothing is counted`() = runTest {
        val repo = NoContactRepositoryImpl(dao, FakePrefs(null), urges, clock)
        repo.state.test { val s = awaitItem(); assertEquals(false, s.isSetUp); assertEquals(0, s.freeTotal); assertEquals(DayKind.NotCounted, s.last30[29]); cancelAndIgnoreRemainingEvents() }
    }
}
