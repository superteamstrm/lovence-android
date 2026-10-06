package com.aleksekhhin.lovence.domain.sos

import com.aleksekhhin.lovence.data.dao.LetterDao
import com.aleksekhhin.lovence.data.entity.LetterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Letter(val id: Long, val text: String, val createdAt: Long)

interface UnsentLettersRepository {
    val letters: Flow<List<Letter>>
    suspend fun keep(text: String): Letter
    suspend fun delete(id: Long)
}

class UnsentLettersRepositoryImpl(private val dao: LetterDao, private val now: () -> Long = System::currentTimeMillis) : UnsentLettersRepository {
    override val letters = dao.all().map { l -> l.map { Letter(it.id, it.text, it.createdAt) } }
    override suspend fun keep(text: String): Letter {
        val at = now()
        val id = dao.insert(LetterEntity(text = text.trim(), createdAt = at))
        return Letter(id, text.trim(), at)
    }
    override suspend fun delete(id: Long) = dao.delete(id)
}
