package com.aleksekhhin.lovence.domain.findwords

import com.aleksekhhin.lovence.data.dao.FindWordsDao
import com.aleksekhhin.lovence.data.entity.FindWordsRequestEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** History: what you asked, what you sent. Screenshots are never kept (prototype FindWordsHistory.html). */
data class WordsRequest(val id: Long, val createdAt: Long, val mode: WordsMode, val tone: WordsTone, val theirMessage: String, val reply: String, val outcome: Outcome) {
    enum class Outcome { Copied, NotCopied, DidNotReply }
}

interface FindWordsRepository {
    val history: Flow<List<WordsRequest>>
    suspend fun add(mode: WordsMode, tone: WordsTone, theirMessage: String, reply: String, outcome: WordsRequest.Outcome): Long
    suspend fun clear()
}

class FindWordsRepositoryImpl(private val dao: FindWordsDao) : FindWordsRepository {
    override val history = dao.all().map { l -> l.map { WordsRequest(it.id, it.createdAt, WordsMode.valueOf(it.mode), WordsTone.valueOf(it.tone), it.theirMessage, it.reply, WordsRequest.Outcome.valueOf(it.outcome)) } }
    override suspend fun add(mode: WordsMode, tone: WordsTone, theirMessage: String, reply: String, outcome: WordsRequest.Outcome) =
        dao.insert(FindWordsRequestEntity(createdAt = System.currentTimeMillis(), mode = mode.name, tone = tone.name, theirMessage = theirMessage, reply = reply, outcome = outcome.name))
    override suspend fun clear() = dao.clear()
}
