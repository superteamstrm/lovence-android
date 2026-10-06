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

@Database(entities = [LetterEntity::class, ReasonEntity::class, UrgeEntity::class, NoContactLogEntity::class, JournalEntryEntity::class, CheckInEntity::class, ProgramProgressEntity::class, ProgramStateEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun letters(): LetterDao
    abstract fun reasons(): ReasonDao
    abstract fun urges(): UrgeDao
    abstract fun noContactLog(): NoContactLogDao
    abstract fun journal(): JournalDao
    abstract fun checkIns(): CheckInDao
    abstract fun programs(): ProgramDao
}
