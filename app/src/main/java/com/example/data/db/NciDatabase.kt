package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 3,
    exportSchema = false
)
abstract class NciDatabase : RoomDatabase() {
    abstract fun nciDao(): NciDao

    companion object {
        @Volatile
        private var INSTANCE: NciDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE training_records ADD COLUMN functionKey TEXT NOT NULL DEFAULT 'CONTROLE_EMOCIONAL'")
                db.execSQL("ALTER TABLE training_records ADD COLUMN responseType TEXT NOT NULL DEFAULT 'CALIBRADO'")
                db.execSQL("ALTER TABLE training_records ADD COLUMN reactionMs INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE training_records ADD COLUMN precisionPct INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE training_records ADD COLUMN respectedDelay INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE training_records ADD COLUMN summaryNote TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN ageGroupKey TEXT NOT NULL DEFAULT 'ADULTO'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN ageGroupSelected INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE training_records ADD COLUMN ageGroupKey TEXT NOT NULL DEFAULT 'ADULTO'")
                db.execSQL("ALTER TABLE training_records ADD COLUMN difficultyKey TEXT NOT NULL DEFAULT 'MEDIO'")
                db.execSQL("ALTER TABLE training_records ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'TREINO'")
                db.execSQL("ALTER TABLE training_records ADD COLUMN impulsivityScore INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE training_records ADD COLUMN choiceType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE training_records ADD COLUMN decisionOutcome TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): NciDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NciDatabase::class.java,
                    "nci_local_database.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
