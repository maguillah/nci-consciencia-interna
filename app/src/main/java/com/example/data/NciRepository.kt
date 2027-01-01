package com.example.data

import com.example.data.db.DailyXpEntity
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.LessonProgressEntity
import com.example.data.db.NciDao
import com.example.data.db.ProgramDayEntity
import com.example.data.db.ScaleAssessmentEntity
import com.example.data.db.SimulationRecordEntity
import com.example.data.db.TrainingRecordEntity
import com.example.data.db.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class NciRepository(private val dao: NciDao) {

    val profile: Flow<UserProfileEntity> = dao.observeProfile().map { it ?: UserProfileEntity() }
    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val trainingRecords: Flow<List<TrainingRecordEntity>> = dao.observeTrainingRecords()
    val simulationRecords: Flow<List<SimulationRecordEntity>> = dao.observeSimulationRecords()
    val programDays: Flow<List<ProgramDayEntity>> = dao.observeProgramDays()
    val scaleAssessments: Flow<List<ScaleAssessmentEntity>> = dao.observeScaleAssessments()
    val diaryEntries: Flow<List<DiaryEntryEntity>> = dao.observeDiaryEntries()
    val recentDailyXp: Flow<List<DailyXpEntity>> = dao.observeRecentDailyXp()

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private suspend fun awardXpAndActivity(xpAmount: Int, markDailyPractice: Boolean = false) {
        val today = todayKey()
        val yesterday = yesterdayKey()
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val newStreak = when (current.lastPracticeDate) {
            today -> maxOf(current.currentStreak, 1)
            yesterday -> current.currentStreak + 1
            else -> 1
        }
        val updated = current.copy(
            totalXp = current.totalXp + xpAmount,
            currentStreak = newStreak,
            lastPracticeDate = today,
            dailyPracticeDate = if (markDailyPractice) today else current.dailyPracticeDate,
            dailyPracticeDone = if (markDailyPractice) true else (current.dailyPracticeDate == today && current.dailyPracticeDone)
        )
        dao.upsertProfile(updated)

        val dayLog = dao.getDailyXpOnce(today) ?: DailyXpEntity(dateKey = today)
        dao.upsertDailyXp(
            dayLog.copy(
                xp = dayLog.xp + xpAmount,
                activitiesCount = dayLog.activitiesCount + 1
            )
        )
    }

    suspend fun toggleSound() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(soundEnabled = !current.soundEnabled))
    }

    suspend fun toggleTheme() {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(current.copy(darkThemeEnabled = !current.darkThemeEnabled))
    }

    suspend fun setAgeGroup(ageGroupKey: String) {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                ageGroupKey = ageGroupKey,
                ageGroupSelected = true
            )
        )
    }

    suspend fun completeLesson(lessonId: Int, alreadyCompleted: Boolean) {
        if (!alreadyCompleted) {
            dao.upsertLessonProgress(
                LessonProgressEntity(
                    lessonId = lessonId,
                    completed = true,
                    completedAt = System.currentTimeMillis()
                )
            )
            awardXpAndActivity(xpAmount = 25)
        } else {
            dao.upsertLessonProgress(
                LessonProgressEntity(
                    lessonId = lessonId,
                    completed = false,
                    completedAt = 0L
                )
            )
        }
    }

    suspend fun recordTrainingCompletion(
        trainingId: Int,
        score: Int,
        metricLabel: String,
        xpEarned: Int,
        functionKey: String,
        responseType: String,
        reactionMs: Int,
        precisionPct: Int,
        respectedDelay: Boolean?,
        summaryNote: String,
        ageGroupKey: String = "ADULTO",
        difficultyKey: String = "MEDIO",
        sourceType: String = "TREINO",
        impulsivityScore: Int = -1,
        choiceType: String = "",
        decisionOutcome: String = "",
        isDailyPractice: Boolean = false
    ): TrainingRecordEntity {
        val entity = TrainingRecordEntity(
            trainingId = trainingId,
            score = score,
            metricLabel = metricLabel,
            xpEarned = xpEarned,
            completedAt = System.currentTimeMillis(),
            functionKey = functionKey,
            responseType = responseType,
            reactionMs = reactionMs,
            precisionPct = precisionPct,
            respectedDelay = when (respectedDelay) {
                true -> 1
                false -> 0
                null -> -1
            },
            summaryNote = summaryNote,
            ageGroupKey = ageGroupKey,
            difficultyKey = difficultyKey,
            sourceType = sourceType,
            impulsivityScore = impulsivityScore,
            choiceType = choiceType,
            decisionOutcome = decisionOutcome
        )
        dao.insertTrainingRecord(entity)
        awardXpAndActivity(xpAmount = xpEarned, markDailyPractice = isDailyPractice)
        return entity
    }

    suspend fun recordSimulation(simulationId: Int, chosenLayer: String, xpEarned: Int) {
        dao.insertSimulationRecord(
            SimulationRecordEntity(
                simulationId = simulationId,
                chosenLayer = chosenLayer,
                xpEarned = xpEarned
            )
        )
        awardXpAndActivity(xpAmount = xpEarned)
    }

    suspend fun saveProgramDay(
        dayNumber: Int,
        situation: String,
        paused: Boolean,
        finalDecision: String,
        regret: Boolean
    ) {
        dao.upsertProgramDay(
            ProgramDayEntity(
                dayNumber = dayNumber,
                situation = situation,
                paused = paused,
                finalDecision = finalDecision,
                regret = regret
            )
        )
        awardXpAndActivity(xpAmount = 35, markDailyPractice = true)
    }

    suspend fun saveScaleAssessment(
        level: Int,
        speedScore: Int,
        precisionScore: Int,
        controlScore: Int,
        totalScore: Int
    ) {
        dao.insertScaleAssessment(
            ScaleAssessmentEntity(
                level = level,
                speedScore = speedScore,
                precisionScore = precisionScore,
                controlScore = controlScore,
                totalScore = totalScore
            )
        )
        awardXpAndActivity(xpAmount = 40)
    }

    suspend fun addDiaryEntry(
        situation: String,
        bodySignal: String,
        actionTaken: String,
        outcome: String,
        brakeAppeared: Boolean
    ) {
        dao.insertDiaryEntry(
            DiaryEntryEntity(
                situation = situation,
                bodySignal = bodySignal,
                actionTaken = actionTaken,
                outcome = outcome,
                brakeAppeared = brakeAppeared
            )
        )
        awardXpAndActivity(xpAmount = 20)
    }

    suspend fun deleteDiaryEntry(id: Int) {
        dao.deleteDiaryEntry(id)
    }
}
