package com.aleksekhhin.lovence.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "letters")
data class LetterEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val text: String, val createdAt: Long)

@Entity(tableName = "reasons")
data class ReasonEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val text: String, val createdAt: Long)

@Entity(tableName = "urges")
data class UrgeEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val heldAt: Long, val source: String)

/** One row per day with something logged: CONTACT or URGE (an urge held that day). Contact-free days are the absence of a row. */
@Entity(tableName = "nocontact_log")
data class NoContactLogEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val epochDay: Long, val kind: String, val at: Long)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val createdAt: Long, val situation: String, val thought: String,
    val feelings: String, val strengthBefore: Int, val strengthAfter: Int, val distortion: String, val reframe: String,
)

/** One mood check-in per day (Home). */
@Entity(tableName = "checkins")
data class CheckInEntity(@PrimaryKey val epochDay: Long, val mood: String, val at: Long)

/** Progress of a program or course: one row per (programId, unit) once started/done/skipped. */
@Entity(tableName = "program_progress", primaryKeys = ["programId", "unit"])
data class ProgramProgressEntity(val programId: String, val unit: Int, val status: String, val at: Long)

/** Which programs are active/paused and since when. */
@Entity(tableName = "program_state")
data class ProgramStateEntity(@PrimaryKey val programId: String, val status: String, val startedAt: Long, val changedAt: Long)

/** Find the words history: the request and the one reply; never the screenshot. */
@Entity(tableName = "find_words_requests")
data class FindWordsRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val mode: String,
    val tone: String,
    val theirMessage: String,
    val reply: String,
    val outcome: String,
)
