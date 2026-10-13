package com.aleksekhhin.lovence.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aleksekhhin.lovence.data.dao.LetterDao
import com.aleksekhhin.lovence.data.dao.ReasonDao
import com.aleksekhhin.lovence.data.dao.UrgeDao
import com.aleksekhhin.lovence.data.dao.NoContactLogDao
import com.aleksekhhin.lovence.data.dao.JournalDao
import com.aleksekhhin.lovence.data.dao.CheckInDao
import com.aleksekhhin.lovence.data.dao.ProgramDao
import com.aleksekhhin.lovence.data.entity.LetterEntity
import com.aleksekhhin.lovence.data.entity.ReasonEntity
import com.aleksekhhin.lovence.data.entity.UrgeEntity
import com.aleksekhhin.lovence.data.entity.NoContactLogEntity
import com.aleksekhhin.lovence.data.entity.JournalEntryEntity
import com.aleksekhhin.lovence.data.entity.CheckInEntity
import com.aleksekhhin.lovence.data.entity.ProgramProgressEntity
import com.aleksekhhin.lovence.data.entity.ProgramStateEntity
import com.aleksekhhin.lovence.data.entity.FindWordsRequestEntity
import com.aleksekhhin.lovence.data.dao.FindWordsDao

@Database(entities = [LetterEntity::class, ReasonEntity::class, UrgeEntity::class, NoContactLogEntity::class, JournalEntryEntity::class, CheckInEntity::class, ProgramProgressEntity::class, ProgramStateEntity::class, FindWordsRequestEntity::class], version = 2, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun letters(): LetterDao
    abstract fun reasons(): ReasonDao
    abstract fun urges(): UrgeDao
    abstract fun noContactLog(): NoContactLogDao
    abstract fun journal(): JournalDao
    abstract fun checkIns(): CheckInDao
    abstract fun programs(): ProgramDao
    abstract fun findWords(): FindWordsDao
}

/** v1 → v2: Find the words history table. */
val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `find_words_requests` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `mode` TEXT NOT NULL, `tone` TEXT NOT NULL, `theirMessage` TEXT NOT NULL, `reply` TEXT NOT NULL, `outcome` TEXT NOT NULL)")
    }
}
