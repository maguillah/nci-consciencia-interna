package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NciAnalyzer
import com.example.data.content.PracticalGamesRepository
import com.example.data.content.TrainingsRepository
import com.example.data.db.ProgramDayEntity
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.AgeGroup
import com.example.data.model.HistoryPeriodFilter
import com.example.data.model.LastTrainingImpact
import com.example.data.model.NciAnalysisReport
import com.example.data.model.NciFunction
import com.example.data.model.NciStateLevel
import com.example.data.model.PeriodScorePoint
import com.example.data.model.PracticalGameItem
import com.example.data.model.TrainingItem
import com.example.ui.theme.NciThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun stateColorFor(level: NciStateLevel): Color {
    val c = NciThemeTokens.colors
    return when (level) {
        NciStateLevel.SEM_DADOS -> MaterialTheme.colorScheme.onSurfaceVariant
        NciStateLevel.FRACO -> c.impulso
        NciStateLevel.IRREGULAR -> Color(0xFFD99543)
        NciStateLevel.CONTROLADO -> c.consciente
        NciStateLevel.FORTE -> c.nciGold
        NciStateLevel.PERFEICAO -> c.success
    }
}

@Composable
fun FiveLevelScaleBar(
    currentState: NciStateLevel,
    modifier: Modifier = Modifier
) {
    val levels = listOf(
        NciStateLevel.FRACO,
        NciStateLevel.IRREGULAR,
        NciStateLevel.CONTROLADO,
        NciStateLevel.FORTE,
        NciStateLevel.PERFEICAO
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            levels.forEach { lvl ->
                val active = currentState == lvl
                val color = stateColorFor(lvl)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (active) 12.dp else 7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) color else color.copy(alpha = 0.22f))
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            levels.forEach { lvl ->
                val active = currentState == lvl
                Text(
                    text = lvl.label.take(if (lvl == NciStateLevel.CONTROLADO) 7 else 9),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (active) stateColorFor(lvl) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PostTrainingImpactView(
    impact: LastTrainingImpact,
    currentState: NciStateLevel,
    onRetry: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onBackToList: () -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "BR")) }
    val stateAccent = stateColorFor(currentState)
    val scoreColor = when {
        impact.result.score >= 80 -> nciColors.success
        impact.result.score >= 55 -> nciColors.nciGold
        else -> nciColors.impulso
    }
    val deltaText = impact.previousFunctionScore?.let { prev ->
        val d = impact.newFunctionScore - prev
        if (d > 0) "+$d pts" else "$d pts"
    } ?: "1º registro da função"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("post_training_result_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DESEMPENHO REGISTRADO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = scoreColor
                    )
                    Text(
                        text = sdf.format(Date(impact.completedAtMs)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${impact.result.score}",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = scoreColor
                    )
                    Text(
                        text = "/ 100 pts • ${NciAnalyzer.responseLabel(impact.result.responseType)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = impact.result.summaryNote.ifBlank { impact.result.metricLabel },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (impact.result.reactionMs > 0) {
                        MetricMiniChip("Tempo", "${impact.result.reactionMs} ms", nciColors.consciente)
                    }
                    if (impact.result.precisionPct >= 0) {
                        MetricMiniChip("Precisão", "${impact.result.precisionPct}%", nciColors.nciGold)
                    }
                    if (impact.result.impulsivityScore >= 0) {
                        val impColor = if (impact.result.impulsivityScore <= 40) nciColors.success else nciColors.impulso
                        MetricMiniChip("Impulso", "${impact.result.impulsivityScore}/100", impColor)
                    }
                    if (impact.result.decisionOutcome.isNotBlank()) {
                        val outOk = impact.result.decisionOutcome == "ACERTO"
                        MetricMiniChip(
                            "Decisão",
                            if (outOk) "Acerto" else "Risco de arrepend.",
                            if (outOk) nciColors.success else nciColors.impulso
                        )
                    }
                    impact.result.respectedDelay?.let { ok ->
                        MetricMiniChip(
                            "Delay",
                            if (ok) "Respeitado" else "Impulso",
                            if (ok) nciColors.success else nciColors.impulso
                        )
                    }
                }
            }
        }

        // Como afetou o estado do NCI
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = stateAccent.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, stateAccent.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "IMPACTO NO ESTADO DO NCI",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = stateAccent
                )
                Text(
                    text = "Estado geral atual: ${currentState.label} (${currentState.scaleCode})",
                    style = MaterialTheme.typography.titleLarge,
                    color = stateAccent
                )
                Text(
                    text = if (impact.previousOverallState != impact.newOverallState) {
                        "Mudança: ${impact.previousOverallState.label} → ${impact.newOverallState.label} • Função ${impact.function.shortLabel}: ${impact.newFunctionScore}/100 ($deltaText)"
                    } else {
                        "Função ${impact.function.label}: ${impact.newFunctionScore}/100 ($deltaText)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FiveLevelScaleBar(currentState = currentState)
                Text(
                    text = currentState.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = onOpenAnalysis,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_analysis_after_training"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
        ) {
            Text("Ver análise completa do NCI", color = MaterialTheme.colorScheme.onPrimary)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onRetry,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) { Text("Refazer") }
            Button(
                onClick = onBackToList,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) { Text(if (impact.isGame) "Jogos" else "Treinos") }
        }
    }
}

@Composable
private fun MetricMiniChip(label: String, value: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun NciAnalysisDashboardView(
    report: NciAnalysisReport,
    programDays: Map<Int, ProgramDayEntity>,
    onStartTraining: (TrainingItem) -> Unit,
    onStartGame: (PracticalGameItem) -> Unit = {}
) {
    val nciColors = NciThemeTokens.colors
    val stateAccent = stateColorFor(report.overallState)
    val recommendedGame = remember(report.recommendedTrainingId) {
        PracticalGamesRepository.findById(report.recommendedTrainingId)
    }
    val recommended = remember(report.recommendedTrainingId) {
        TrainingsRepository.all.firstOrNull { it.id == report.recommendedTrainingId }
    }
    val week1 = (1..7).mapNotNull { programDays[it] }
    val week4 = (23..30).mapNotNull { programDays[it] }
    val w1Pct = if (week1.isEmpty()) null else (week1.count { it.paused } * 100) / week1.size
    val w4Pct = if (week4.isEmpty()) null else (week4.count { it.paused } * 100) / week4.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Análise Real do NCI", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Calculado pelo desempenho real nos treinos (XP não define o nível).",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }

        // Card de Estado Geral na escala Fraco -> Perfeição
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_overall_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, stateAccent.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ESTADO GERAL • ${report.overallState.scaleCode}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = stateAccent
                        )
                        Text(
                            text = "${report.totalAttempts} registro(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = report.overallState.label,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = stateAccent
                        )
                        if (report.totalAttempts > 0) {
                            Text(
                                text = "${report.overallScore}/100",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    }
                    FiveLevelScaleBar(currentState = report.overallState)
                    Text(
                        text = report.overallState.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = report.missingForNextLevel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Diagnóstico honesto de fadiga
        item {
            val fColor = if (report.possibleFatigue) nciColors.impulso else nciColors.success
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_fatigue_card"),
                shape = RoundedCornerShape(18.dp),
                color = fColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, fColor.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Diagnóstico de fadiga",
                            tint = fColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (report.possibleFatigue) "Possível Fadiga do NCI Detectada" else "Diagnóstico de Fadiga",
                            style = MaterialTheme.typography.titleMedium,
                            color = fColor
                        )
                    }
                    Text(
                        text = report.fatigueReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (report.possibleFatigue) {
                        Text(
                            text = "Protocolos de recuperação recomendados (toque para fazer):",
                            style = MaterialTheme.typography.labelSmall,
                            color = nciColors.nciGold
                        )
                        report.recoveryProtocolIds.forEach { id ->
                            val proto = TrainingsRepository.all.firstOrNull { it.id == id }
                            if (proto != null) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onStartTraining(proto) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, nciColors.borderSubtle)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${proto.code} — ${proto.title}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = "Iniciar", tint = nciColors.nciGold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Treino ou jogo recomendado para subir de nível
        if (recommendedGame != null || recommended != null) {
            item {
                val recCode = recommendedGame?.code ?: recommended?.code.orEmpty()
                val recTitle = recommendedGame?.title ?: recommended?.title.orEmpty()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = nciColors.nciGoldContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (recommendedGame != null) "PRÓXIMO JOGO RECOMENDADO" else "PRÓXIMO TREINO RECOMENDADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = nciColors.nciGold
                        )
                        Text("$recCode — $recTitle", style = MaterialTheme.typography.titleMedium)
                        Text(report.recommendedReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = {
                                if (recommendedGame != null) onStartGame(recommendedGame)
                                else if (recommended != null) onStartTraining(recommended)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                        ) {
                            Text("Praticar agora", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        // Análise por função do NCI (5 funções)
        item {
            Text("Desempenho por Função do NCI", style = MaterialTheme.typography.titleMedium)
        }
        items(report.byFunction, key = { it.function.key }) { fn ->
            val color = stateColorFor(fn.state)
            val animFrac by animateFloatAsState(
                targetValue = (fn.avgScore / 100f).coerceIn(0f, 1f),
                animationSpec = tween(550),
                label = "fn_${fn.function.key}"
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(fn.function.label, style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.16f)) {
                            Text(
                                text = if (fn.attempts == 0) "Sem dados" else "${fn.state.label} • ${fn.avgScore}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = color,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { animFrac },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = color,
                        trackColor = nciColors.borderSubtle.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (fn.attempts == 0) {
                            "Nenhum registro ainda nesta função."
                        } else {
                            "${fn.attempts} registro(s) • Desvio ${fn.stdDev.toInt()} • Último: ${fn.lastResponseNote ?: "-"}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Relatório de Comportamento (métricas globais de ação)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analysis_behavior_report_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Relatório de Comportamento", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${report.trainingsAttempts} treino(s) • ${report.gamesAttempts} jogo(s) prático(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = nciColors.nciGold
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricMiniChip("Controle", "${report.controlScore}/100", nciColors.success)
                        report.avgImpulsivity?.let {
                            MetricMiniChip("Impulsiv.", "$it/100", if (it <= 40) nciColors.success else nciColors.impulso)
                        }
                        MetricMiniChip("Constância", "${report.consistencyPct}%", nciColors.consciente)
                        report.avgReactionMs?.let {
                            MetricMiniChip("Reação", "$it ms", nciColors.consciente)
                        }
                        report.avgPrecisionPct?.let {
                            MetricMiniChip("Precisão", "$it%", nciColors.nciGold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PeriodCompareBox(
                            title = "Acertos × Arrepend.",
                            leftLabel = "${report.goodDecisionsCount} ok",
                            rightLabel = "${report.regretDecisionsCount} risco",
                            modifier = Modifier.weight(1f)
                        )
                        PeriodCompareBox(
                            title = "Escolhas sociais",
                            leftLabel = "Ag ${report.aggressiveChoices}",
                            rightLabel = "Ne ${report.neutralChoices} / Co ${report.conciliatoryChoices}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (report.strongestFunction != null) {
                        Text(
                            text = "Ponto forte: ${report.strongestFunction.label} • A melhorar: ${report.weakestFunction.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Relatório por Faixa Etária
        item {
            Text("Relatório por Faixa Etária", style = MaterialTheme.typography.titleMedium)
        }
        items(report.byAgeGroup, key = { it.ageGroup.key }) { ag ->
            val agColor = stateColorFor(ag.state)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (ag.attempts > 0) agColor.copy(alpha = 0.4f) else nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${ag.ageGroup.label} — ${ag.ageGroup.phaseTitle}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Surface(shape = RoundedCornerShape(8.dp), color = agColor.copy(alpha = 0.16f)) {
                            Text(
                                text = if (ag.attempts == 0) "Sem dados" else "${ag.state.label} • ${ag.avgScore}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = agColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (ag.attempts == 0) {
                        Text(
                            "Nenhum registro nessa faixa ainda. Sugestão inicial: ${ag.recommendedActionTitle}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            "${ag.trainingsCount} treino(s) e ${ag.gamesCount} jogo(s) • Controle ${ag.avgControl}/100 • Constância ${ag.consistencyPct}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ag.avgReactionMs?.let { MetricMiniChip("ms", "$it", nciColors.consciente) }
                            ag.avgPrecisionPct?.let { MetricMiniChip("Prec.", "$it%", nciColors.nciGold) }
                            ag.avgImpulsivity?.let { MetricMiniChip("Impulso", "$it", if (it <= 40) nciColors.success else nciColors.impulso) }
                        }
                        Text(
                            "Forte: ${ag.strongestFunction?.shortLabel ?: "-"} • Melhorar: ${ag.weakestFunction?.shortLabel ?: "-"} • Praticar: ${ag.recommendedActionTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = nciColors.nciGold
                        )
                    }
                }
            }
        }

        // Gráfico de evolução diária (7 dias — nota real)
        item {
            ScoreTrendChartCard(
                title = "Evolução Real — Últimos 7 Dias",
                subtitle = "Média diária de desempenho (0 a 100)",
                points = report.dailyStatePoints
            )
        }

        // Gráfico de evolução semanal + comparação entre períodos
        item {
            ScoreTrendChartCard(
                title = "Comparação Semanal (4 Semanas)",
                subtitle = "Constância semana após semana",
                points = report.weeklyStatePoints
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comparação entre Períodos", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PeriodCompareBox(
                            title = "7d recentes vs ant.",
                            leftLabel = report.recent7Avg?.let { "$it pts" } ?: "—",
                            rightLabel = report.previous7Avg?.let { "$it pts" } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                        PeriodCompareBox(
                            title = "30d: Sem. 1 × Sem. 4",
                            leftLabel = w1Pct?.let { "$it% pausa" } ?: "—",
                            rightLabel = w4Pct?.let { "$it% pausa" } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Teoria e método de Carlos César Gabriel dos Santos. Indicador educativo offline, não é diagnóstico médico.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PeriodCompareBox(
    title: String,
    leftLabel: String,
    rightLabel: String,
    modifier: Modifier = Modifier
) {
    val nciColors = NciThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, nciColors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$leftLabel  ×  $rightLabel", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun ScoreTrendChartCard(
    title: String,
    subtitle: String,
    points: List<PeriodScorePoint>
) {
    val nciColors = NciThemeTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, nciColors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(110.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { pt ->
                    val frac = (pt.avgScore / 100f).coerceIn(0f, 1f)
                    val barColor = when {
                        pt.attempts == 0 -> nciColors.borderSubtle
                        pt.avgScore >= 80 -> nciColors.nciGold
                        pt.avgScore >= 65 -> nciColors.consciente
                        pt.avgScore >= 45 -> Color(0xFFD99543)
                        else -> nciColors.impulso
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (pt.attempts > 0) {
                            Text("${pt.avgScore}", style = MaterialTheme.typography.labelSmall, color = barColor)
                            Spacer(Modifier.height(3.dp))
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(68.dp)) {
                            val w = size.width * 0.6f
                            val x = (size.width - w) / 2f
                            drawRoundRect(
                                color = nciColors.borderSubtle.copy(alpha = 0.4f),
                                topLeft = Offset(x, 0f),
                                size = Size(w, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                            val h = (size.height * frac).coerceAtLeast(if (pt.attempts > 0) 6.dp.toPx() else 0f)
                            if (h > 0f) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.65f))),
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingHistoryView(
    records: List<TrainingRecordEntity>
) {
    val nciColors = NciThemeTokens.colors
    var selectedFunction by remember { mutableStateOf<NciFunction?>(null) }
    var selectedPeriod by remember { mutableStateOf(HistoryPeriodFilter.ALL) }
    var selectedSource by remember { mutableStateOf<String?>(null) } // null, "TREINO", "JOGO"
    var selectedAge by remember { mutableStateOf<AgeGroup?>(null) }
    var trainingSearch by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")) }

    val filtered = remember(records, selectedFunction, selectedPeriod, selectedSource, selectedAge, trainingSearch) {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        records.filter { rec ->
            val fn = if (rec.functionKey.isNotBlank() && rec.functionKey != "CONTROLE_EMOCIONAL") {
                NciFunction.fromKey(rec.functionKey)
            } else {
                NciAnalyzer.functionForTraining(rec.trainingId)
            }
            val fnOk = selectedFunction == null || fn == selectedFunction
            val src = if (rec.sourceType == "JOGO" || rec.trainingId >= 100) "JOGO" else "TREINO"
            val srcOk = selectedSource == null || src == selectedSource
            val ageOk = selectedAge == null || rec.ageGroupKey == selectedAge?.key
            val periodOk = selectedPeriod.days?.let { days ->
                (now - rec.completedAt) <= days * dayMs
            } ?: true
            val title = NciAnalyzer.trainingTitle(rec.trainingId).lowercase()
            val code = NciAnalyzer.trainingCode(rec.trainingId).lowercase()
            val q = trainingSearch.trim().lowercase()
            val qOk = q.isEmpty() || title.contains(q) || code.contains(q) || rec.summaryNote.lowercase().contains(q) || rec.metricLabel.lowercase().contains(q)
            fnOk && srcOk && ageOk && periodOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Histórico Completo", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${filtered.size} registro(s) com data, hora e resposta real do NCI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }
        item {
            OutlinedTextField(
                value = trainingSearch,
                onValueChange = { trainingSearch = it },
                modifier = Modifier.fillMaxWidth().testTag("history_search_input"),
                placeholder = { Text("Filtrar por treino ou resposta...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (trainingSearch.isNotEmpty()) {
                        IconButton(onClick = { trainingSearch = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = nciColors.nciGold,
                    unfocusedBorderColor = nciColors.borderSubtle
                )
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryPeriodFilter.entries.forEach { pf ->
                    FilterChip(
                        selected = selectedPeriod == pf,
                        onClick = { selectedPeriod = pf },
                        label = { Text(pf.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.conscienteContainer,
                            selectedLabelColor = nciColors.consciente
                        )
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFunction == null,
                    onClick = { selectedFunction = null },
                    label = { Text("Todas funções") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = nciColors.nciGoldContainer,
                        selectedLabelColor = nciColors.nciGold
                    )
                )
                NciFunction.entries.forEach { fn ->
                    FilterChip(
                        selected = selectedFunction == fn,
                        onClick = { selectedFunction = if (selectedFunction == fn) null else fn },
                        label = { Text(fn.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.nciGoldContainer,
                            selectedLabelColor = nciColors.nciGold
                        )
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSource == "TREINO",
                    onClick = { selectedSource = if (selectedSource == "TREINO") null else "TREINO" },
                    label = { Text("Só Treinos") }
                )
                FilterChip(
                    selected = selectedSource == "JOGO",
                    onClick = { selectedSource = if (selectedSource == "JOGO") null else "JOGO" },
                    label = { Text("Só Jogos") }
                )
                AgeGroup.entries.forEach { ag ->
                    FilterChip(
                        selected = selectedAge == ag,
                        onClick = { selectedAge = if (selectedAge == ag) null else ag },
                        label = { Text(ag.label) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = "Nenhum registro encontrado para os filtros selecionados. Conclua um treino para começar o histórico.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { rec ->
                val fn = if (rec.functionKey.isNotBlank() && rec.functionKey != "CONTROLE_EMOCIONAL") {
                    NciFunction.fromKey(rec.functionKey)
                } else {
                    NciAnalyzer.functionForTraining(rec.trainingId)
                }
                val scoreColor = when {
                    rec.score >= 80 -> nciColors.success
                    rec.score >= 60 -> nciColors.nciGold
                    rec.score >= 45 -> Color(0xFFD99543)
                    else -> nciColors.impulso
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            val kind = if (rec.sourceType == "JOGO" || rec.trainingId >= 100) "Jogo" else "Treino"
                            val agLabel = AgeGroup.fromKey(rec.ageGroupKey).label
                            Text(
                                text = "${sdf.format(Date(rec.completedAt))} • $kind • $agLabel • ${fn.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${rec.score}/100",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = scoreColor
                            )
                        }
                        Text(
                            text = "${NciAnalyzer.trainingCode(rec.trainingId)} — ${NciAnalyzer.trainingTitle(rec.trainingId)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = rec.summaryNote.ifBlank { rec.metricLabel },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricMiniChip("Resposta", NciAnalyzer.responseLabel(rec.responseType), scoreColor)
                            if (rec.reactionMs > 0) MetricMiniChip("ms", "${rec.reactionMs}", nciColors.consciente)
                            if (rec.precisionPct >= 0) MetricMiniChip("Prec.", "${rec.precisionPct}%", nciColors.nciGold)
                            if (rec.impulsivityScore >= 0) MetricMiniChip("Impulso", "${rec.impulsivityScore}", if (rec.impulsivityScore <= 40) nciColors.success else nciColors.impulso)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}
