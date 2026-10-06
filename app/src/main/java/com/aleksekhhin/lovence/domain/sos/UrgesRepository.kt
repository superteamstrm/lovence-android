package com.aleksekhhin.lovence.domain.sos

import com.aleksekhhin.lovence.data.dao.UrgeDao
import com.aleksekhhin.lovence.data.entity.UrgeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Urge(val id: Long, val heldAt: Long, val source: String)

/** An urge "held" = the user reached Kept instead of texting. Logged, never punished. */
interface UrgesRepository {
    val urges: Flow<List<Urge>>
    suspend fun logHeld(source: String)
}

class UrgesRepositoryImpl(private val dao: UrgeDao, private val now: () -> Long = System::currentTimeMillis) : UrgesRepository {
    override val urges = dao.all().map { l -> l.map { Urge(it.id, it.heldAt, it.source) } }
    override suspend fun logHeld(source: String) { dao.insert(UrgeEntity(heldAt = now(), source = source)) }
}
