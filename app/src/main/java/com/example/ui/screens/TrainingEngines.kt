package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundManager
import com.example.data.model.TrainingItem
import com.example.data.model.TrainingResultData
import com.example.ui.theme.NciThemeTokens
import kotlinx.coroutines.delay

@Composable
fun CountdownStepsEngine(
    training: TrainingItem,
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val steps = training.steps
    var currentIndex by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var remaining by remember(currentIndex) {
        mutableIntStateOf(steps.getOrNull(currentIndex)?.seconds ?: 3)
    }
    var stepsAwaitingOutcome by remember { mutableStateOf(false) }
    var skippedCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, currentIndex, stepsAwaitingOutcome) {
        if (!running || stepsAwaitingOutcome) return@LaunchedEffect
        val total = steps.getOrNull(currentIndex)?.seconds ?: 3
        remaining = total
        while (remaining > 0) {
            delay(1000L)
            remaining -= 1
            if (remaining > 0) sound.playTick()
        }
        sound.playBreathCue()
        sound.vibrateLight()
        if (currentIndex < steps.lastIndex) {
            currentIndex += 1
        } else {
            running = false
            stepsAwaitingOutcome = true
        }
    }

    val currentStep = steps.getOrNull(currentIndex)
    val totalSteps = steps.size.coerceAtLeast(1)
    val progress = if (stepsAwaitingOutcome) 1f else currentIndex.toFloat() / totalSteps.toFloat()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = nciColors.nciGold,
            trackColor = nciColors.borderSubtle
        )

        if (stepsAwaitingOutcome) {
            // Registro honesto de como o NCI respondeu neste protocolo
            val penalty = (skippedCount * 6).coerceAtMost(20)
            val promptTitle: String
            val options: List<Triple<String, Int, Pair<String, Boolean?>>> // label, score, responseType to respectedDelay
            when (training.id) {
                1, 31, 33 -> {
                    promptTitle = "Você respeitou o delay / pausa silenciosa?"
                    options = listOf(
                        Triple("Sim, respeitei o delay inteiro", 96 - penalty, "DELAY_RESPEITADO" to true),
                        Triple("Parcial — oscilei no meio", 64 - penalty / 2, "DELAY_NAO_RESPEITADO" to false),
                        Triple("Não — agi rápido no impulso", 32, "DELAY_NAO_RESPEITADO" to false)
                    )
                }
                5, 6 -> {
                    promptTitle = "No freio na raiva / anti-explosão, como seu NCI respondeu?"
                    options = listOf(
                        Triple("Segurei o impulso com firmeza", 95 - penalty, "SEGUROU_RAIVA" to true),
                        Triple("Respirei, mas ainda fiquei tenso", 66 - penalty / 2, "DELAY_RESPEITADO" to true),
                        Triple("O impulso falou mais alto", 30, "EXPLODIU_RAIVA" to false)
                    )
                }
                7 -> {
                    promptTitle = "Diante do medo, como você reagiu?"
                    options = listOf(
                        Triple("Agi com calma e coragem calibrada", 96 - penalty, "CORAGEM_AGIU" to true),
                        Triple("Dei meio passo com hesitação", 66 - penalty / 2, "CORAGEM_AGIU" to true),
                        Triple("Travei e recuei", 34, "CORAGEM_TRAVOU" to false)
                    )
                }
                8 -> {
                    promptTitle = "Você completou os 5 passos da correção de decisão?"
                    options = listOf(
                        Triple("Sim, os 5 passos sem mais impulso", 96 - penalty, "CORRECAO_5_PASSOS" to true),
                        Triple("Fiz parte, depois apressei", 62 - penalty / 2, "CORRECAO_IMPULSO" to false),
                        Triple("Tentei consertar com mais impulso", 30, "CORRECAO_IMPULSO" to false)
                    )
                }
                else -> {
                    promptTitle = "Como seu NCI respondeu ao final deste protocolo?"
                    options = listOf(
                        Triple("Firme, calmo e presente", 94 - penalty, "CALIBRADO" to true),
                        Triple("Irregular / oscilando com pressa", 60, "DELAY_NAO_RESPEITADO" to false),
                        Triple("No impulso / sem conseguir pausar", 32, "IMPULSO_ANTECIPADO" to false)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "REGISTRO REAL DA RESPOSTA",
                        style = MaterialTheme.typography.labelSmall,
                        color = nciColors.nciGold
                    )
                    Text(
                        text = promptTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (skippedCount > 0) {
                        Text(
                            text = "Você avançou $skippedCount passo(s) antes do tempo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = nciColors.impulso
                        )
                    }
                    options.forEach { (label, score, meta) ->
                        val color = when {
                            score >= 80 -> nciColors.success
                            score >= 55 -> nciColors.nciGold
                            else -> nciColors.impulso
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onComplete(
                                        TrainingResultData(
                                            score = score.coerceIn(15, 100),
                                            metricLabel = "$label ($score/100)",
                                            responseType = meta.first,
                                            summaryNote = if (skippedCount > 0) {
                                                "$label • $skippedCount passo(s) adiantado(s)"
                                            } else {
                                                "$label • ${steps.size} passos"
                                            },
                                            respectedDelay = meta.second
                                        )
                                    )
                                }
                                .testTag("protocol_outcome_${meta.first.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = color.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Passo ${currentIndex + 1} de ${steps.size}",
                style = MaterialTheme.typography.labelSmall,
                color = nciColors.nciGold
            )
            if (currentStep != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = currentStep.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = currentStep.instruction,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(nciColors.nciGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${remaining}s",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = nciColors.nciGold
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        sound.playTap()
                        running = !running
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("training_start_pause_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = nciColors.nciGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(if (running) "Pausar" else "Iniciar passo")
                }
                Button(
                    onClick = {
                        sound.playTap()
                        if (remaining > 0) skippedCount += 1
                        if (currentIndex < steps.lastIndex) {
                            currentIndex += 1
                            running = true
                        } else {
                            running = false
                            stepsAwaitingOutcome = true
                        }
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Avançar")
                }
            }
        }
    }
}

@Composable
fun BreathingPacerEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var running by remember { mutableStateOf(false) }
    var phaseLabel by remember { mutableStateOf("Pronto para respirar") }
    var phaseTarget by remember { mutableStateOf(0.55f) }
    var cyclesDone by remember { mutableIntStateOf(0) }
    val targetCycles = 4
    var countdown by remember { mutableIntStateOf(4) }

    val animatedScale by animateFloatAsState(
        targetValue = phaseTarget,
        animationSpec = tween(durationMillis = 3600),
        label = "breath_circle"
    )

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        cyclesDone = 0
        while (cyclesDone < targetCycles && running) {
            phaseLabel = "Inspire devagar"
            phaseTarget = 1f
            sound.playBreathCue()
            for (s in 4 downTo 1) {
                countdown = s
                delay(1000L)
                if (!running) return@LaunchedEffect
            }

            phaseLabel = "Segure em silêncio"
            for (s in 2 downTo 1) {
                countdown = s
                delay(1000L)
                if (!running) return@LaunchedEffect
            }

            phaseLabel = "Solte o ar longo"
            phaseTarget = 0.42f
            sound.playTick()
            for (s in 4 downTo 1) {
                countdown = s
                delay(1000L)
                if (!running) return@LaunchedEffect
            }

            cyclesDone += 1
        }
        if (running) {
            running = false
            phaseLabel = "Ciclos concluídos"
            onComplete(
                TrainingResultData(
                    score = 94,
                    metricLabel = "$targetCycles/$targetCycles ciclos completos",
                    responseType = "CALIBRADO",
                    summaryNote = "Respiração guiada completa ($targetCycles ciclos de calma).",
                    precisionPct = 100,
                    respectedDelay = true
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ciclos: $cyclesDone / $targetCycles",
            style = MaterialTheme.typography.labelSmall,
            color = nciColors.nciGold
        )
        Box(
            modifier = Modifier.size(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(200.dp)) {
                val radius = (size.minDimension / 2f) * animatedScale
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            nciColors.nciGoldGlow.copy(alpha = 0.45f),
                            nciColors.nciGold.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    radius = radius * 1.15f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
                drawCircle(
                    color = nciColors.nciGold.copy(alpha = 0.72f),
                    radius = radius * 0.78f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (running) "${countdown}s" else "NCI",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Button(
            onClick = {
                sound.playTap()
                running = !running
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("breathing_start_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = nciColors.nciGold,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(if (running) "Interromper" else "Iniciar respiração guiada")
        }
        if (!running && cyclesDone > 0 && cyclesDone < targetCycles) {
            Button(
                onClick = {
                    val pct = (cyclesDone * 100) / targetCycles
                    onComplete(
                        TrainingResultData(
                            score = pct.coerceIn(30, 80),
                            metricLabel = "$cyclesDone/$targetCycles ciclos",
                            responseType = "DELAY_NAO_RESPEITADO",
                            summaryNote = "Encerrou antes do fim ($cyclesDone/$targetCycles ciclos).",
                            precisionPct = pct,
                            respectedDelay = false
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("Registrar tentativa parcial ($cyclesDone/$targetCycles)")
            }
        }
    }
}

@Composable
fun BodyChecklistEngine(
    items: List<String>,
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val checkedStates = remember(items) { mutableStateListOf(*Array(items.size) { false }) }
    var evaluated by remember { mutableStateOf(false) }
    val tensionCount = checkedStates.count { it }
    val isLocked = tensionCount >= 2

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Marque apenas os sinais presentes no seu corpo agora:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        items.forEachIndexed { idx, label ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !evaluated) {
                        checkedStates[idx] = !checkedStates[idx]
                        sound.playTap()
                    },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (checkedStates[idx]) nciColors.impulso.copy(alpha = 0.5f) else nciColors.borderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checkedStates[idx],
                        onCheckedChange = {
                            if (!evaluated) {
                                checkedStates[idx] = it
                                sound.playTap()
                            }
                        },
                        colors = CheckboxDefaults.colors(checkedColor = nciColors.impulso)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (!evaluated) {
            Button(
                onClick = {
                    evaluated = true
                    sound.playBreathCue()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("body_check_evaluate_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = nciColors.nciGold,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Avaliar Trava ou Flui")
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isLocked) nciColors.impulsoContainer else nciColors.successContainer,
                border = BorderStroke(1.dp, if (isLocked) nciColors.impulso else nciColors.success)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isLocked) "Corpo TRAVA ($tensionCount sinais)" else "Corpo FLUI ($tensionCount sinal)",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isLocked) nciColors.impulso else nciColors.success
                    )
                    Text(
                        text = if (isLocked) {
                            "Regra do método: não decida agora. Você seguiu essa leitura?"
                        } else {
                            "Baixa tensão corporal. A leitura do corpo faz sentido com seu estado agora?"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isLocked) {
                        Button(
                            onClick = {
                                onComplete(
                                    TrainingResultData(
                                        score = 92,
                                        metricLabel = "TRAVA ($tensionCount) • Pausou",
                                        responseType = "TRAVA_PAUSOU",
                                        summaryNote = "Corpo travou ($tensionCount sinais) e respeitou a pausa.",
                                        respectedDelay = true
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                        ) { Text("Li certo e vou pausar", color = MaterialTheme.colorScheme.onPrimary) }
                        Button(
                            onClick = {
                                onComplete(
                                    TrainingResultData(
                                        score = 35,
                                        metricLabel = "TRAVA ($tensionCount) • Ignorou",
                                        responseType = "TRAVA_IGNOROU",
                                        summaryNote = "Corpo travou ($tensionCount sinais), mas decidiu mesmo assim.",
                                        respectedDelay = false
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) { Text("Vou decidir agora mesmo no impulso") }
                    } else {
                        Button(
                            onClick = {
                                onComplete(
                                    TrainingResultData(
                                        score = 95,
                                        metricLabel = "FLUI ($tensionCount) • Lúcido",
                                        responseType = "FLUI_LUCIDO",
                                        summaryNote = "Corpo fluiu ($tensionCount sinais) com leitura confirmada.",
                                        respectedDelay = true
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = nciColors.success)
                        ) { Text("Confirmar leitura FLUI", color = MaterialTheme.colorScheme.onPrimary) }
                        Button(
                            onClick = {
                                onComplete(
                                    TrainingResultData(
                                        score = 55,
                                        metricLabel = "Leitura duvidosa ($tensionCount)",
                                        responseType = "TRAVA_PAUSOU",
                                        summaryNote = "Notou diferença entre checklist e sensação real.",
                                        respectedDelay = true
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) { Text("Não bateu — vou rechecar depois") }
                    }
                }
            }
        }
    }
}
