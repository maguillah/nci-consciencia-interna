package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val lastPracticeDate: String = "",
    val soundEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = true,
    val dailyPracticeDate: String = "",
    val dailyPracticeDone: Boolean = false,
    val ageGroupKey: String = "ADULTO",
    val ageGroupSelected: Boolean = false
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: Int,
    val completed: Boolean = false,
    val completedAt: Long = 0L
)

@Entity(tableName = "training_records")
data class TrainingRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trainingId: Int,
    val score: Int,
    val metricLabel: String,
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val functionKey: String = "CONTROLE_EMOCIONAL",
    val responseType: String = "CALIBRADO",
    val reactionMs: Int = -1,
    val precisionPct: Int = -1,
    val respectedDelay: Int = -1, // -1=N/A, 0=Não, 1=Sim
    val summaryNote: String = "",
    val ageGroupKey: String = "ADULTO",
    val difficultyKey: String = "MEDIO",
    val sourceType: String = "TREINO", // "TREINO" | "JOGO"
    val impulsivityScore: Int = -1,    // 0..100
    val choiceType: String = "",
    val decisionOutcome: String = ""   // "ACERTO" | "ARREPENDIMENTO" | ""
)

@Entity(tableName = "simulation_records")
data class SimulationRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val simulationId: Int,
    val chosenLayer: String, // "IMPULSO", "NCI", "CONSCIENTE"
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "program_30_days")
data class ProgramDayEntity(
    @PrimaryKey val dayNumber: Int, // 1..30
    val situation: String,
    val paused: Boolean,
    val finalDecision: String,
    val regret: Boolean,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scale_assessments")
data class ScaleAssessmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val level: Int, // 0..5
    val speedScore: Int,
    val precisionScore: Int,
    val controlScore: Int,
    val totalScore: Int,
    val assessedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val situation: String,
    val bodySignal: String,
    val actionTaken: String,
    val outcome: String,
    val brakeAppeared: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_xp_log")
data class DailyXpEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val xp: Int = 0,
    val activitiesCount: Int = 0
)
