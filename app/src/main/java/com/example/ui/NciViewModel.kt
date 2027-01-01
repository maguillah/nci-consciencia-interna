package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.NciAnalyzer
import com.example.data.NciRepository
import com.example.data.content.AgeTrainingAdapter
import com.example.data.content.LessonsRepository
import com.example.data.content.PracticalGamesRepository
import com.example.data.content.SimulationsRepository
import com.example.data.content.TrainingsRepository
import com.example.data.db.DailyXpEntity
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.LessonProgressEntity
import com.example.data.db.NciDatabase
import com.example.data.db.ProgramDayEntity
import com.example.data.db.ScaleAssessmentEntity
import com.example.data.db.SimulationRecordEntity
import com.example.data.db.TrainingRecordEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AgeGroup
import com.example.data.model.LastTrainingImpact
import com.example.data.model.NciAnalysisReport
import com.example.data.model.PracticalGameItem
import com.example.data.model.TrainingItem
import com.example.data.model.TrainingResultData
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DayBarData(
    val shortLabel: String,
    val dateKey: String,
    val xp: Int
)

data class NciUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val completedLessonIds: Set<Int> = emptySet(),
    val trainingRecords: List<TrainingRecordEntity> = emptyList(),
    val simulationRecords: List<SimulationRecordEntity> = emptyList(),
    val programDays: Map<Int, ProgramDayEntity> = emptyMap(),
    val scaleAssessments: List<ScaleAssessmentEntity> = emptyList(),
    val diaryEntries: List<DiaryEntryEntity> = emptyList(),
    val sevenDayChart: List<DayBarData> = emptyList(),
    val dailyPractice: TrainingItem = TrainingsRepository.all.first(),
    val analysis: NciAnalysisReport = NciAnalyzer.analyze(emptyList())
) {
    val activeAgeGroup: AgeGroup get() = AgeGroup.fromKey(profile.ageGroupKey)
    val level: Int get() = (profile.totalXp / 200) + 1
    val levelTitle: String
        get() = when {
            level >= 10 -> "Domínio Sereno"
            level >= 7 -> "NCI Consolidado"
            level >= 5 -> "Freio Estável"
            level >= 3 -> "Presença Ativa"
            else -> "Despertar do Freio"
        }
    val xpInCurrentLevel: Int get() = profile.totalXp % 200
    val xpProgressFraction: Float get() = (xpInCurrentLevel / 200f).coerceIn(0f, 1f)
    val completedTrainingsCount: Int get() = trainingRecords.filter { it.trainingId < 100 }.map { it.trainingId }.toSet().size
    val completedGamesCount: Int get() = trainingRecords.filter { it.trainingId >= 100 }.map { it.trainingId }.toSet().size
    val completedSimulationsCount: Int get() = simulationRecords.map { it.simulationId }.toSet().size
    val latestScaleLevel: Int? get() = scaleAssessments.firstOrNull()?.level
    val totalLessons: Int get() = LessonsRepository.all.size
    val totalTrainings: Int get() = TrainingsRepository.all.size
    val totalSimulations: Int get() = SimulationsRepository.all.size
    val isDailyPracticeDoneToday: Boolean
        get() = profile.dailyPracticeDone && profile.dailyPracticeDate == todayIso()
}

private fun todayIso(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

class NciViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NciDatabase.getInstance(application)
    private val repo = NciRepository(db.nciDao())
    val sound = SoundManager(application)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    private fun dailyTrainingFor(ageGroup: AgeGroup): TrainingItem {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val pool = AgeTrainingAdapter.trainingsFor(ageGroup)
        return pool[dayOfYear % pool.size]
    }

    private data class CoreSlice(
        val profile: UserProfileEntity,
        val lessons: List<LessonProgressEntity>,
        val trainings: List<TrainingRecordEntity>,
        val simulations: List<SimulationRecordEntity>
    )

    private val coreFlow = combine(
        repo.profile,
        repo.lessonProgress,
        repo.trainingRecords,
        repo.simulationRecords
    ) { profile, lessons, trainings, simulations ->
        sound.enabled = profile.soundEnabled
        CoreSlice(profile, lessons, trainings, simulations)
    }

    private data class ExtraSlice(
        val program: List<ProgramDayEntity>,
        val scale: List<ScaleAssessmentEntity>,
        val diary: List<DiaryEntryEntity>,
        val xpLog: List<DailyXpEntity>
    )

    private val extraFlow = combine(
        repo.programDays,
        repo.scaleAssessments,
        repo.diaryEntries,
        repo.recentDailyXp
    ) { program, scale, diary, xpLog ->
        ExtraSlice(program, scale, diary, xpLog)
    }

    val uiState: StateFlow<NciUiState> = combine(coreFlow, extraFlow) { core, extra ->
        val xpByDate = extra.xpLog.associateBy { it.dateKey }
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfLabel = SimpleDateFormat("EEE", Locale("pt", "BR"))
        val chart = (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = sdfKey.format(cal.time)
            val label = sdfLabel.format(cal.time).replace(".", "").take(3)
                .replaceFirstChar { it.uppercase() }
            DayBarData(
                shortLabel = if (offset == 0) "Hoje" else label,
                dateKey = key,
                xp = xpByDate[key]?.xp ?: 0
            )
        }
        val activeAge = AgeGroup.fromKey(core.profile.ageGroupKey)
        val daily = dailyTrainingFor(activeAge)
        val report = NciAnalyzer.analyze(core.trainings, activeAgeGroup = activeAge)
        NciUiState(
            profile = core.profile,
            completedLessonIds = core.lessons.filter { it.completed }.map { it.lessonId }.toSet(),
            trainingRecords = core.trainings,
            simulationRecords = core.simulations,
            programDays = extra.program.associateBy { it.dayNumber },
            scaleAssessments = extra.scale,
            diaryEntries = extra.diary,
            sevenDayChart = chart,
            dailyPractice = daily,
            analysis = report
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NciUiState(dailyPractice = dailyTrainingFor(AgeGroup.ADULTO))
    )

    fun toggleSound() {
        viewModelScope.launch {
            repo.toggleSound()
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repo.toggleTheme()
        }
    }

    fun setAgeGroup(group: AgeGroup) {
        viewModelScope.launch {
            repo.setAgeGroup(group.key)
            sound.playSuccess()
            _toastEvents.tryEmit("Faixa etária definida: ${group.label} (${group.phaseTitle})")
        }
    }

    fun toggleLessonComplete(lessonId: Int) {
        viewModelScope.launch {
            val done = uiState.value.completedLessonIds.contains(lessonId)
            repo.completeLesson(lessonId, done)
            if (!done) {
                sound.playSuccess()
                sound.vibrateLight()
                _toastEvents.tryEmit("Lição concluída • +25 XP")
            } else {
                sound.playTap()
            }
        }
    }

    fun recordTrainingResult(
        training: TrainingItem,
        result: TrainingResultData,
        onImpactReady: (LastTrainingImpact) -> Unit = {}
    ) {
        val xp = result.xpOverride ?: training.xpReward
        val function = NciAnalyzer.functionForTraining(training.id)
        val activeAge = uiState.value.activeAgeGroup
        val beforeRecords = uiState.value.trainingRecords
        val beforeReport = NciAnalyzer.analyze(beforeRecords, activeAgeGroup = activeAge)
        val prevFnMeta = beforeReport.byFunction.firstOrNull { it.function == function }
        val prevFnScore = if (prevFnMeta != null && prevFnMeta.attempts > 0) prevFnMeta.avgScore else null
        val isDaily = training.id == uiState.value.dailyPractice.id
        val effectiveAgeKey = if (result.sourceType == "JOGO") result.ageGroupKey else activeAge.key
        val inferredImpulsivity = if (result.impulsivityScore >= 0) result.impulsivityScore else when {
            result.respectedDelay == false -> 85
            result.score >= 80 -> 18
            result.score >= 60 -> 38
            else -> 72
        }
        val inferredOutcome = result.decisionOutcome.ifBlank {
            if (result.score >= 65) "ACERTO" else "ARREPENDIMENTO"
        }

        viewModelScope.launch {
            val savedEntity = repo.recordTrainingCompletion(
                trainingId = training.id,
                score = result.score.coerceIn(0, 100),
                metricLabel = result.metricLabel,
                xpEarned = xp,
                functionKey = function.key,
                responseType = result.responseType,
                reactionMs = result.reactionMs,
                precisionPct = result.precisionPct,
                respectedDelay = result.respectedDelay,
                summaryNote = result.summaryNote,
                ageGroupKey = effectiveAgeKey,
                difficultyKey = result.difficultyKey,
                sourceType = result.sourceType,
                impulsivityScore = inferredImpulsivity,
                choiceType = result.choiceType,
                decisionOutcome = inferredOutcome,
                isDailyPractice = isDaily
            )
            val afterReport = NciAnalyzer.analyze(listOf(savedEntity) + beforeRecords, activeAgeGroup = activeAge)
            val newFnScore = afterReport.byFunction.first { it.function == function }.avgScore

            val impact = LastTrainingImpact(
                training = training,
                result = result.copy(
                    ageGroupKey = effectiveAgeKey,
                    impulsivityScore = inferredImpulsivity,
                    decisionOutcome = inferredOutcome
                ),
                previousOverallState = beforeReport.overallState,
                newOverallState = afterReport.overallState,
                previousFunctionScore = prevFnScore,
                newFunctionScore = newFnScore,
                function = function,
                completedAtMs = savedEntity.completedAt,
                isGame = result.sourceType == "JOGO" || training.id >= 100
            )
            onImpactReady(impact)
            if (result.score >= 65) {
                sound.playSuccess()
            } else {
                sound.playWarning()
            }
            sound.vibrateLight()
            _toastEvents.tryEmit("Resultado salvo: ${afterReport.overallState.label} • +$xp XP")
        }
    }

    fun recordGameResult(
        game: PracticalGameItem,
        result: TrainingResultData,
        onImpactReady: (LastTrainingImpact) -> Unit = {}
    ) {
        val asTraining = PracticalGamesRepository.asTrainingItem(game)
        recordTrainingResult(
            training = asTraining,
            result = result.copy(sourceType = "JOGO", ageGroupKey = game.ageGroup.key),
            onImpactReady = onImpactReady
        )
    }

    fun recordSimulation(simulationId: Int, layer: String, xp: Int) {
        viewModelScope.launch {
            repo.recordSimulation(simulationId, layer, xp)
            sound.playSuccess()
            sound.vibrateLight()
            _toastEvents.tryEmit("Simulação registrada • +$xp XP")
        }
    }

    fun saveProgramDay(
        dayNumber: Int,
        situation: String,
        paused: Boolean,
        finalDecision: String,
        regret: Boolean
    ) {
        viewModelScope.launch {
            repo.saveProgramDay(dayNumber, situation, paused, finalDecision, regret)
            sound.playSuccess()
            sound.vibrateLight()
            _toastEvents.tryEmit("Dia $dayNumber salvo na ficha • +35 XP")
        }
    }

    fun saveScaleAssessment(
        level: Int,
        speedScore: Int,
        precisionScore: Int,
        controlScore: Int,
        totalScore: Int
    ) {
        viewModelScope.launch {
            repo.saveScaleAssessment(level, speedScore, precisionScore, controlScore, totalScore)
            sound.playSuccess()
            sound.vibrateLight()
            _toastEvents.tryEmit("Autodiagnóstico NCI-$level salvo • +40 XP")
        }
    }

    fun addDiaryEntry(
        situation: String,
        bodySignal: String,
        actionTaken: String,
        outcome: String,
        brakeAppeared: Boolean
    ) {
        viewModelScope.launch {
            repo.addDiaryEntry(situation, bodySignal, actionTaken, outcome, brakeAppeared)
            sound.playSuccess()
            sound.vibrateLight()
            _toastEvents.tryEmit("Registro salvo no Diário • +20 XP")
        }
    }

    fun deleteDiaryEntry(id: Int) {
        viewModelScope.launch {
            repo.deleteDiaryEntry(id)
            sound.playTap()
        }
    }

    fun showMessage(msg: String) {
        _toastEvents.tryEmit(msg)
    }
}
