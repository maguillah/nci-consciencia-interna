package com.example

import com.example.data.NciAnalyzer
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.NciFunction
import com.example.data.model.NciStateLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NciAnalyzerTest {

    @Test
    fun emptyRecordsReturnsSemDados() {
        val report = NciAnalyzer.analyze(emptyList())
        assertEquals(NciStateLevel.SEM_DADOS, report.overallState)
        assertEquals(0, report.totalAttempts)
        assertFalse(report.possibleFatigue)
    }

    @Test
    fun impulsiveScoresClassifyAsFraco() {
        val now = System.currentTimeMillis()
        val records = listOf(
            TrainingRecordEntity(trainingId = 17, score = 24, metricLabel = "Impulso", xpEarned = 10, completedAt = now, functionKey = NciFunction.FREIO.key, responseType = "IMPULSO_ANTECIPADO", respectedDelay = 0),
            TrainingRecordEntity(trainingId = 20, score = 26, metricLabel = "Agora", xpEarned = 15, completedAt = now - 1000, functionKey = NciFunction.FREIO.key, responseType = "RECOMPENSA_IMEDIATA", respectedDelay = 0),
            TrainingRecordEntity(trainingId = 19, score = 22, metricLabel = "Agressiva", xpEarned = 50, completedAt = now - 2000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key, responseType = "AGRESSIVA", respectedDelay = 0)
        )
        val report = NciAnalyzer.analyze(records)
        assertEquals(NciStateLevel.FRACO, report.overallState)
        assertTrue(report.possibleFatigue)
    }

    @Test
    fun highVarianceScoresClassifyAsIrregular() {
        val now = System.currentTimeMillis()
        val records = listOf(
            TrainingRecordEntity(trainingId = 17, score = 95, metricLabel = "310 ms", xpEarned = 55, completedAt = now, functionKey = NciFunction.FREIO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 19, score = 25, metricLabel = "Agressiva", xpEarned = 50, completedAt = now - 1000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key, respectedDelay = 0),
            TrainingRecordEntity(trainingId = 4, score = 92, metricLabel = "TRAVA", xpEarned = 35, completedAt = now - 2000, functionKey = NciFunction.CORPO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 10, score = 30, metricLabel = "Caiu", xpEarned = 55, completedAt = now - 3000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key, respectedDelay = 0)
        )
        val report = NciAnalyzer.analyze(records)
        assertEquals(NciStateLevel.IRREGULAR, report.overallState)
        assertTrue(report.possibleFatigue)
    }

    @Test
    fun highConsistentMultiDayMultiFunctionClassifiesAsPerfeicao() {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val records = listOf(
            TrainingRecordEntity(trainingId = 17, score = 96, metricLabel = "310 ms", xpEarned = 55, completedAt = now, functionKey = NciFunction.FREIO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 19, score = 98, metricLabel = "Conciliadora", xpEarned = 50, completedAt = now - 1000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 7, score = 95, metricLabel = "Agiu", xpEarned = 45, completedAt = now - 2000, functionKey = NciFunction.CORAGEM.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 4, score = 94, metricLabel = "FLUI", xpEarned = 35, completedAt = now - 3000, functionKey = NciFunction.CORPO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 8, score = 96, metricLabel = "5 passos", xpEarned = 50, completedAt = now - dayMs, functionKey = NciFunction.CORRECAO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 20, score = 98, metricLabel = "Esperou 2min", xpEarned = 65, completedAt = now - dayMs - 1000, functionKey = NciFunction.FREIO.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 10, score = 92, metricLabel = "92%", xpEarned = 55, completedAt = now - dayMs - 2000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key, respectedDelay = 1),
            TrainingRecordEntity(trainingId = 1, score = 95, metricLabel = "Delay ok", xpEarned = 35, completedAt = now - 2 * dayMs, functionKey = NciFunction.FREIO.key, respectedDelay = 1)
        )
        val report = NciAnalyzer.analyze(records)
        assertEquals(NciStateLevel.PERFEICAO, report.overallState)
        assertFalse(report.possibleFatigue)
    }

    @Test
    fun performanceDropDetectsPossibleFatigue() {
        val now = System.currentTimeMillis()
        val records = listOf(
            // Recentes baixos
            TrainingRecordEntity(trainingId = 17, score = 50, metricLabel = "800 ms", xpEarned = 55, completedAt = now, functionKey = NciFunction.FREIO.key),
            TrainingRecordEntity(trainingId = 19, score = 52, metricLabel = "Neutra", xpEarned = 50, completedAt = now - 1000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key),
            TrainingRecordEntity(trainingId = 4, score = 48, metricLabel = "Oscilou", xpEarned = 35, completedAt = now - 2000, functionKey = NciFunction.CORPO.key),
            TrainingRecordEntity(trainingId = 8, score = 55, metricLabel = "Parcial", xpEarned = 50, completedAt = now - 3000, functionKey = NciFunction.CORRECAO.key),
            // Anteriores altos
            TrainingRecordEntity(trainingId = 17, score = 90, metricLabel = "340 ms", xpEarned = 55, completedAt = now - 10_000, functionKey = NciFunction.FREIO.key),
            TrainingRecordEntity(trainingId = 19, score = 92, metricLabel = "Conciliadora", xpEarned = 50, completedAt = now - 11_000, functionKey = NciFunction.CONTROLE_EMOCIONAL.key),
            TrainingRecordEntity(trainingId = 7, score = 88, metricLabel = "Agiu", xpEarned = 45, completedAt = now - 12_000, functionKey = NciFunction.CORAGEM.key)
        )
        val report = NciAnalyzer.analyze(records)
        assertTrue(report.possibleFatigue)
        assertEquals(listOf(23, 24, 25, 26, 27), report.recoveryProtocolIds)
    }
}
