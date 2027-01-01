package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NciDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM training_records ORDER BY completedAt DESC")
    fun observeTrainingRecords(): Flow<List<TrainingRecordEntity>>

    @Insert
    suspend fun insertTrainingRecord(record: TrainingRecordEntity)

    @Query("SELECT * FROM simulation_records ORDER BY completedAt DESC")
    fun observeSimulationRecords(): Flow<List<SimulationRecordEntity>>

    @Insert
    suspend fun insertSimulationRecord(record: SimulationRecordEntity)

    @Query("SELECT * FROM program_30_days ORDER BY dayNumber ASC")
    fun observeProgramDays(): Flow<List<ProgramDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgramDay(entry: ProgramDayEntity)

    @Query("SELECT * FROM scale_assessments ORDER BY assessedAt DESC")
    fun observeScaleAssessments(): Flow<List<ScaleAssessmentEntity>>

    @Insert
    suspend fun insertScaleAssessment(entity: ScaleAssessmentEntity)

    @Query("SELECT * FROM diary_entries ORDER BY createdAt DESC")
    fun observeDiaryEntries(): Flow<List<DiaryEntryEntity>>

    @Insert
    suspend fun insertDiaryEntry(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteDiaryEntry(id: Int)

    @Query("SELECT * FROM daily_xp_log ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentDailyXp(): Flow<List<DailyXpEntity>>

    @Query("SELECT * FROM daily_xp_log WHERE dateKey = :dateKey")
    suspend fun getDailyXpOnce(dateKey: String): DailyXpEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyXp(entry: DailyXpEntity)
}
