package com.aleksekhhin.lovence.domain.stats

import com.aleksekhhin.lovence.domain.sos.UrgesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class SosStats(val urgesHeldThisWeek: Int, val daysOfNoContact: Int)

interface SosStatsRepository { val stats: Flow<SosStats> }

/** "days of no contact" = the cumulative No Contact total (0 until it is set up). */
class SosStatsRepositoryImpl(
    urges: UrgesRepository,
    noContact: com.aleksekhhin.lovence.domain.nocontact.NoContactRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : SosStatsRepository {
    override val stats: Flow<SosStats> = kotlinx.coroutines.flow.combine(urges.urges, noContact.state) { list, nc ->
        val today = LocalDate.now(clock)
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay(clock.zone).toInstant().toEpochMilli()
        SosStats(urgesHeldThisWeek = list.count { it.heldAt >= weekStart }, daysOfNoContact = nc.freeTotal)
    }
}
