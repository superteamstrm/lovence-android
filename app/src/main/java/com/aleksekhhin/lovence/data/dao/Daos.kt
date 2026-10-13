package com.aleksekhhin.lovence.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aleksekhhin.lovence.data.entity.LetterEntity
import com.aleksekhhin.lovence.data.entity.ReasonEntity
import com.aleksekhhin.lovence.data.entity.UrgeEntity
import com.aleksekhhin.lovence.data.entity.NoContactLogEntity
import com.aleksekhhin.lovence.data.entity.JournalEntryEntity
import com.aleksekhhin.lovence.data.entity.CheckInEntity
import com.aleksekhhin.lovence.data.entity.ProgramProgressEntity
import com.aleksekhhin.lovence.data.entity.ProgramStateEntity
import androidx.room.OnConflictStrategy
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LetterDao {
    @Query("SELECT * FROM letters ORDER BY createdAt DESC") fun all(): Flow<List<LetterEntity>>
    @Insert suspend fun insert(e: LetterEntity): Long
    @Query("DELETE FROM letters WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface ReasonDao {
    @Query("SELECT * FROM reasons ORDER BY createdAt DESC") fun all(): Flow<List<ReasonEntity>>
    @Insert suspend fun insert(e: ReasonEntity): Long
    @Query("DELETE FROM reasons WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface UrgeDao {
    @Query("SELECT * FROM urges ORDER BY heldAt DESC") fun all(): Flow<List<UrgeEntity>>
    @Insert suspend fun insert(e: UrgeEntity): Long
}

@Dao
interface NoContactLogDao {
    @Query("SELECT * FROM nocontact_log ORDER BY epochDay DESC") fun all(): Flow<List<NoContactLogEntity>>
    @Insert suspend fun insert(e: NoContactLogEntity): Long
    @Query("DELETE FROM nocontact_log") suspend fun clear()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC") fun all(): Flow<List<JournalEntryEntity>>
    @Insert suspend fun insert(e: JournalEntryEntity): Long
    @Query("DELETE FROM journal_entries WHERE id = :id") suspend fun delete(id: Long)
    @Query("DELETE FROM journal_entries") suspend fun clear()
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins ORDER BY epochDay DESC") fun all(): Flow<List<CheckInEntity>>
    @Upsert suspend fun upsert(e: CheckInEntity)
    @Query("DELETE FROM checkins WHERE epochDay = :day") suspend fun delete(day: Long)
}

@Dao
interface ProgramDao {
    @Query("SELECT * FROM program_progress") fun progress(): Flow<List<ProgramProgressEntity>>
    @Query("SELECT * FROM program_state") fun states(): Flow<List<ProgramStateEntity>>
    @Upsert suspend fun upsert(e: ProgramProgressEntity)
    @Upsert suspend fun upsert(e: ProgramStateEntity)
    @Query("DELETE FROM program_state WHERE programId = :id") suspend fun deleteState(id: String)
}

@Dao
interface FindWordsDao {
    @Query("SELECT * FROM find_words_requests ORDER BY createdAt DESC") fun all(): Flow<List<com.aleksekhhin.lovence.data.entity.FindWordsRequestEntity>>
    @Insert suspend fun insert(e: com.aleksekhhin.lovence.data.entity.FindWordsRequestEntity): Long
    @Query("DELETE FROM find_words_requests") suspend fun clear()
}
