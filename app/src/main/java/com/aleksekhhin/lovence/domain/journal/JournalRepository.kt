package com.aleksekhhin.lovence.domain.journal

import com.aleksekhhin.lovence.data.dao.JournalDao
import com.aleksekhhin.lovence.data.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class JournalEntry(
    val id: Long, val createdAt: Long, val situation: String, val thought: String, val feelings: List<String>,
    val strengthBefore: Int, val strengthAfter: Int, val distortion: String, val reframe: String,
)

data class NewEntry(val situation: String, val thought: String, val feelings: List<String>, val strengthBefore: Int, val strengthAfter: Int, val distortion: String, val reframe: String)

interface JournalRepository {
    val entries: Flow<List<JournalEntry>>
    suspend fun add(e: NewEntry): Long
    suspend fun delete(id: Long)
}

class JournalRepositoryImpl(private val dao: JournalDao, private val now: () -> Long = System::currentTimeMillis) : JournalRepository {
    override val entries = dao.all().map { l -> l.map { JournalEntry(it.id, it.createdAt, it.situation, it.thought, it.feelings.split('|').filter { f -> f.isNotBlank() }, it.strengthBefore, it.strengthAfter, it.distortion, it.reframe) } }
    override suspend fun add(e: NewEntry) = dao.insert(JournalEntryEntity(createdAt = now(), situation = e.situation.trim(), thought = e.thought.trim(), feelings = e.feelings.joinToString("|"), strengthBefore = e.strengthBefore, strengthAfter = e.strengthAfter, distortion = e.distortion, reframe = e.reframe.trim()))
    override suspend fun delete(id: Long) = dao.delete(id)
}

/** The CBT distortion the stub coach names for a thought. Replaced by the AI backend later; the UI only sees the result. */
fun nameDistortion(thought: String): String {
    val t = thought.lowercase()
    return when {
        listOf("they’re", "they are", "they think", "talking to", "someone new", "they must").any { it in t } -> "Mind reading"
        listOf("always", "never", "forever", "will always").any { it in t } -> "Catastrophising"
        listOf("my fault", "i ruined", "i should have").any { it in t } -> "Personalising"
        else -> "All-or-nothing"
    }
}
