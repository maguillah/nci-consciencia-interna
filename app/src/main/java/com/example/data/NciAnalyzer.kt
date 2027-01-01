package com.example.data

import com.example.data.content.TrainingsRepository
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.FunctionAnalysis
import com.example.data.model.NciAnalysisReport
import com.example.data.model.NciFunction
import com.example.data.model.NciStateLevel
import com.example.data.model.PeriodScorePoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object NciAnalyzer {

    /**
     * Mapeia cada um dos 39 treinos para a sua função principal do NCI.
     */
    fun functionForTraining(trainingId: Int): NciFunction = when (trainingId) {
        1, 15, 16, 17, 20, 31, 33, 35, 38 -> NciFunction.FREIO
        7, 11, 14 -> NciFunction.CORAGEM
        2, 4, 21, 27, 32 -> NciFunction.CORPO
        8, 13, 22, 30, 36, 39 -> NciFunction.CORRECAO
        else -> NciFunction.CONTROLE_EMOCIONAL // 3,5,6,9,10,12,18,19,23,24,25,26,28,29,34,37
    }

    /**
     * Retorna o treino mais direto para fortalecer cada função.
     */
    fun recommendedTrainingFor(function: NciFunction): Pair<Int, String> = when (function) {
        NciFunction.FREIO -> 17 to "Treino direto de latência e controle do disparo impulsivo (Impulso vs NCI em ms)."
        NciFunction.CORAGEM -> 7 to "Protocolo prático de coragem calibrada para agir com calma mesmo diante do medo."
        NciFunction.CORPO -> 4 to "Checklist Trava / Flui para melhorar a leitura corporal antes de decidir."
        NciFunction.CORRECAO -> 8 to "Os 5 passos para interromper decisões erradas sem reagir com mais impulso."
        NciFunction.CONTROLE_EMOCIONAL -> 19 to "Teste Social comparando respostas agressiva, neutra e conciliadora."
    }

    /**
     * Calcula desvio padrão populacional das pontuações reais.
     */
    fun computeStdDev(scores: List<Int>): Float {
        if (scores.size < 2) return 0f
        val mean = scores.average()
        val variance = scores.map { (it - mean).pow(2.0) }.average()
        return sqrt(variance).toFloat()
    }

    /**
     * Classificação honesta estritamente baseada no desempenho registrado (nunca em XP!).
     */
    fun classifyState(
        scores: List<Int>,
        distinctFunctions: Int = 1,
        distinctDays: Int = 1,
        isOverall: Boolean = false
    ): NciStateLevel {
        if (scores.isEmpty()) return NciStateLevel.SEM_DADOS
        val avg = scores.average()
        val stdDev = computeStdDev(scores)

        // Oscilação alta (resultado bom e ruim alternados) indica estado Irregular
        if (scores.size >= 3 && stdDev >= 22f && avg >= 45.0) {
            return NciStateLevel.IRREGULAR
        }

        return when {
            avg < 45.0 -> NciStateLevel.FRACO
            avg < 65.0 -> NciStateLevel.IRREGULAR
            avg < 80.0 -> NciStateLevel.CONTROLADO
            avg < 92.0 -> NciStateLevel.FORTE
            isOverall && (scores.size < 8 || distinctFunctions < 3 || stdDev > 10f) -> NciStateLevel.FORTE
            !isOverall && (scores.size < 2 || stdDev > 10f) -> NciStateLevel.FORTE
            isOverall && distinctDays < 2 && scores.size < 10 -> NciStateLevel.FORTE
            else -> NciStateLevel.PERFEICAO
        }
    }

    fun analyze(records: List<TrainingRecordEntity>): NciAnalysisReport {
        val sortedDesc = records.sortedByDescending { it.completedAt }
        val allScores = sortedDesc.map { it.score }
        val overallAvg = if (allScores.isEmpty()) 0 else allScores.average().roundToInt()
        val overallStd = computeStdDev(allScores)

        val sdfDay = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val distinctDays = sortedDesc.map { sdfDay.format(Date(it.completedAt)) }.toSet().size
        val distinctFunctions = sortedDesc.map {
            if (it.functionKey.isNotBlank()) it.functionKey else functionForTraining(it.trainingId).key
        }.toSet().size

        val overallState = classifyState(
            scores = allScores,
            distinctFunctions = distinctFunctions,
            distinctDays = distinctDays,
            isOverall = true
        )

        val byFunction = NciFunction.entries.map { fn ->
            val fnRecords = sortedDesc.filter {
                val mappedKey = if (it.functionKey.isNotBlank() && it.functionKey != "CONTROLE_EMOCIONAL") {
                    it.functionKey
                } else {
                    functionForTraining(it.trainingId).key
                }
                mappedKey == fn.key
            }
            val fnScores = fnRecords.map { it.score }
            val avg = if (fnScores.isEmpty()) 0 else fnScores.average().roundToInt()
            val std = computeStdDev(fnScores)
            val state = classifyState(fnScores, isOverall = false)
            val lastNote = fnRecords.firstOrNull()?.let { rec ->
                rec.summaryNote.ifBlank { rec.metricLabel }
            }
            FunctionAnalysis(
                function = fn,
                attempts = fnRecords.size,
                avgScore = avg,
                stdDev = std,
                state = state,
                lastResponseNote = lastNote
            )
        }

        // Função mais fraca: prioriza funções já medidas com menor média; se todas vazias, Freio
        val weakestFn = byFunction
            .filter { it.attempts > 0 }
            .minByOrNull { it.avgScore }
            ?.function
            ?: NciFunction.FREIO

        val (recId, recReason) = recommendedTrainingFor(weakestFn)
        val weakestMeta = byFunction.first { it.function == weakestFn }
        val fullReason = if (weakestMeta.attempts == 0) {
            "Comece medindo seu freio interno. $recReason"
        } else {
            "Menor média atual em ${weakestFn.label} (${weakestMeta.avgScore}/100). $recReason"
        }

        val (nextLevel, missingText) = computeNextLevelRequirement(
            overallState = overallState,
            avg = overallAvg,
            std = overallStd,
            total = sortedDesc.size,
            distinctFunctions = distinctFunctions,
            distinctDays = distinctDays
        )

        // Detecção honesta de possível fadiga do NCI
        val recent4 = sortedDesc.take(4)
        val prior = sortedDesc.drop(4).take(6)
        val recent4Avg = if (recent4.isNotEmpty()) recent4.map { it.score }.average() else 0.0
        val priorAvg = if (prior.isNotEmpty()) prior.map { it.score }.average() else recent4Avg
        val recent4Std = computeStdDev(recent4.map { it.score })
        val recentImpulsiveCount = recent4.count { it.respectedDelay == 0 || it.score < 45 }

        val dropDetected = recent4.size >= 3 && prior.size >= 2 && (priorAvg - recent4Avg) >= 15.0
        val swingDetected = recent4.size >= 4 && recent4Std >= 24f
        val impulsiveBurst = recent4.size >= 3 && recentImpulsiveCount >= 2

        val possibleFatigue = dropDetected || swingDetected || impulsiveBurst
        val fatigueReason = when {
            dropDetected -> "Queda de ${(priorAvg - recent4Avg).roundToInt()} pontos nos últimos treinos em comparação ao período anterior. Isso sugere possível fadiga do NCI."
            impulsiveBurst -> "$recentImpulsiveCount dos últimos ${recent4.size} registros tiveram disparo impulsivo ou pontuação abaixo de 45. Desacelere antes de decisões importantes."
            swingDetected -> "Oscilação alta nos últimos resultados (desvio ${recent4Std.roundToInt()} pts): sinal típico de fadiga, sono curto ou excesso de estímulos."
            else -> "Sem sinal forte de fadiga nos registros recentes. Mantenha pausas curtas para preservar a clareza."
        }

        // Comparação 7 dias recentes vs 7 dias anteriores
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val last7 = sortedDesc.filter { now - it.completedAt <= 7 * dayMs }
        val prev7 = sortedDesc.filter { (now - it.completedAt) in (7 * dayMs + 1)..(14 * dayMs) }
        val recent7Avg = if (last7.isNotEmpty()) last7.map { it.score }.average().roundToInt() else null
        val previous7Avg = if (prev7.isNotEmpty()) prev7.map { it.score }.average().roundToInt() else null

        // Gráfico diário real dos últimos 7 dias (média de desempenho, NÃO XP)
        val sdfLabel = SimpleDateFormat("EEE", Locale("pt", "BR"))
        val byDateKey = sortedDesc.groupBy { sdfDay.format(Date(it.completedAt)) }
        val dailyPoints = (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = sdfDay.format(cal.time)
            val label = if (offset == 0) "Hoje" else sdfLabel.format(cal.time).replace(".", "").take(3).replaceFirstChar { it.uppercase() }
            val list = byDateKey[key].orEmpty()
            PeriodScorePoint(
                label = label,
                avgScore = if (list.isEmpty()) 0 else list.map { it.score }.average().roundToInt(),
                attempts = list.size
            )
        }

        // Gráfico semanal (últimas 4 semanas)
        val weeklyPoints = (3 downTo 0).map { weeksAgo ->
            val start = now - (weeksAgo + 1) * 7 * dayMs
            val end = now - weeksAgo * 7 * dayMs
            val slice = sortedDesc.filter { it.completedAt in (start + 1)..end }
            val label = when (weeksAgo) {
                0 -> "Esta sem."
                1 -> "Sem. -1"
                2 -> "Sem. -2"
                else -> "Sem. -3"
            }
            PeriodScorePoint(
                label = label,
                avgScore = if (slice.isEmpty()) 0 else slice.map { it.score }.average().roundToInt(),
                attempts = slice.size
            )
        }

        return NciAnalysisReport(
            totalAttempts = sortedDesc.size,
            overallScore = overallAvg,
            overallStdDev = overallStd,
            overallState = overallState,
            byFunction = byFunction,
            weakestFunction = weakestFn,
            recommendedTrainingId = recId,
            recommendedReason = fullReason,
            missingForNextLevel = missingText,
            nextLevel = nextLevel,
            possibleFatigue = possibleFatigue,
            fatigueReason = fatigueReason,
            recoveryProtocolIds = listOf(23, 24, 25, 26, 27), // F1..F5 protocolos antifadiga
            recent7Avg = recent7Avg,
            previous7Avg = previous7Avg,
            dailyStatePoints = dailyPoints,
            weeklyStatePoints = weeklyPoints
        )
    }

    private fun computeNextLevelRequirement(
        overallState: NciStateLevel,
        avg: Int,
        std: Float,
        total: Int,
        distinctFunctions: Int,
        distinctDays: Int
    ): Pair<NciStateLevel?, String> = when (overallState) {
        NciStateLevel.SEM_DADOS -> NciStateLevel.CONTROLADO to "Conclua pelo menos 1 treino com resposta real registrada para iniciar a análise."
        NciStateLevel.FRACO -> NciStateLevel.IRREGULAR to "Falta elevar sua média em +${(45 - avg).coerceAtLeast(1)} pts (mín. 45/100), respeitando o delay de 1s e evitando respostas impulsivas."
        NciStateLevel.IRREGULAR -> {
            val needAvg = (65 - avg).coerceAtLeast(0)
            val msg = buildList {
                if (needAvg > 0) add("subir +$needAvg pts na média (mín. 65/100)")
                if (std >= 22f) add("reduzir a oscilação entre treinos (desvio atual ${std.roundToInt()}, meta < 22)")
            }.joinToString(" e ").ifBlank { "manter mais 2 treinos estáveis" }
            NciStateLevel.CONTROLADO to "Para chegar a Controlado: $msg."
        }
        NciStateLevel.CONTROLADO -> NciStateLevel.FORTE to "Para chegar a Forte: elevar média para 80/100 (faltam ${(80 - avg).coerceAtLeast(0)} pts) com estabilidade e sem quedas bruscas."
        NciStateLevel.FORTE -> {
            val gaps = buildList {
                if (avg < 92) add("média ≥ 92/100 (faltam ${92 - avg} pts)")
                if (total < 8) add("pelo menos 8 registros (faltam ${8 - total})")
                if (distinctFunctions < 3) add("treinar ao menos 3 funções do NCI (faltam ${3 - distinctFunctions})")
                if (std > 10f) add("consistência alta (desvio ≤ 10, atual ${std.roundToInt()})")
                if (distinctDays < 2) add("praticar em ao menos 2 dias distintos")
            }
            val text = if (gaps.isEmpty()) "Mantenha a consistência no próximo treino." else "Para Perfeição (NCI-5): ${gaps.joinToString(", ")}."
            NciStateLevel.PERFEICAO to text
        }
        NciStateLevel.PERFEICAO -> null to "Nível máximo atingido: mantenha a constância semanal e revise sinais de fadiga sempre que necessário."
    }

    fun responseLabel(responseType: String): String = when (responseType) {
        "IMPULSO_ANTECIPADO" -> "Impulso antecipado"
        "DELAY_RESPEITADO" -> "Delay respeitado"
        "DELAY_NAO_RESPEITADO" -> "Não segurou o delay"
        "RECOMPENSA_IMEDIATA" -> "Recompensa imediata"
        "ESPEROU_2MIN" -> "Esperou 2 minutos"
        "AGRESSIVA" -> "Resposta agressiva"
        "NEUTRA" -> "Resposta neutra"
        "CONCILIADORA" -> "Resposta conciliadora"
        "SEGUROU_RAIVA" -> "Segurei o impulso"
        "EXPLODIU_RAIVA" -> "Explosão impulsiva"
        "CORAGEM_AGIU" -> "Agiu com coragem"
        "CORAGEM_TRAVOU" -> "Travou no medo"
        "CORRECAO_5_PASSOS" -> "5 passos completos"
        "CORRECAO_IMPULSO" -> "Corrigiu com impulso"
        "TRAVA_PAUSOU" -> "Trava detectado (pausou)"
        "TRAVA_IGNOROU" -> "Trava ignorado"
        "FLUI_LUCIDO" -> "Flui com lucidez"
        "QUEDA_PALITO" -> "Palito caiu"
        "PRECISAO_ALTA" -> "Precisão elevada"
        "AUTOTESTE_CORPO" -> "Corpo primeiro"
        "AUTOTESTE_EMOCAO" -> "Emoção primeiro"
        "AUTOTESTE_LOGICO" -> "Cálculo silencioso"
        "AUTOTESTE_SENTIMENTO" -> "Sentimento rápido"
        "AB_ESCOLHEU_B" -> "Escolheu B após 5s"
        "AB_ESCOLHEU_A" -> "Escolheu A após 5s"
        else -> "Calibrado"
    }

    fun trainingTitle(trainingId: Int): String =
        TrainingsRepository.all.firstOrNull { it.id == trainingId }?.title ?: "Treino #$trainingId"

    fun trainingCode(trainingId: Int): String =
        TrainingsRepository.all.firstOrNull { it.id == trainingId }?.code ?: "T$trainingId"
}
