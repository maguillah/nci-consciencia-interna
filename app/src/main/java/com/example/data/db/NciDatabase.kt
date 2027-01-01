package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LessonProgressEntity::class,
        TrainingRecordEntity::class,
        SimulationRecordEntity::class,
        ProgramDayEntity::class,
        ScaleAssessmentEntity::class,
        DiaryEntryEntity::class,
        DailyXpEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NciDatabase : RoomDatabase() {
    abstract fun nciDao(): NciDao

    companion object {
        @Volatile
        private var INSTANCE: NciDatabase? = null

        fun getInstance(context: Context): NciDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NciDatabase::class.java,
                    "nci_local_database.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
