package com.aleksekhhin.lovence.domain.sos

import com.aleksekhhin.lovence.data.dao.ReasonDao
import com.aleksekhhin.lovence.data.entity.ReasonEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Reason(val id: Long, val text: String, val createdAt: Long)

interface ReasonsRepository {
    val reasons: Flow<List<Reason>>
    suspend fun add(text: String)
    suspend fun delete(id: Long)
}

class ReasonsRepositoryImpl(private val dao: ReasonDao, private val now: () -> Long = System::currentTimeMillis) : ReasonsRepository {
    override val reasons = dao.all().map { l -> l.map { Reason(it.id, it.text, it.createdAt) } }
    override suspend fun add(text: String) { dao.insert(ReasonEntity(text = text.trim(), createdAt = now())) }
    override suspend fun delete(id: Long) = dao.delete(id)
}
