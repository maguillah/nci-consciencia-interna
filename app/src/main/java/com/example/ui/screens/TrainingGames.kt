package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundManager
import com.example.data.model.SocialScenario
import com.example.data.model.TrainingQuizItem
import com.example.data.model.TrainingResultData
import com.example.ui.theme.NciThemeTokens
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun SandpileStickGame(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var grainsRemoved by remember { mutableIntStateOf(0) }
    var instability by remember { mutableFloatStateOf(0.08f) }
    var gameOver by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }
    val targetGrains = 10

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Toque devagar fora do centro para retirar areia sem derrubar o palito dourado.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Grãos retirados: $grainsRemoved/$targetGrains", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
            Text("Precisão: ${((1f - instability) * 100).toInt().coerceIn(0, 100)}%", style = MaterialTheme.typography.labelSmall, color = if (instability > 0.7f) nciColors.impulso else nciColors.success)
        }
        LinearProgressIndicator(
            progress = { instability.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = if (instability > 0.65f) nciColors.impulso else nciColors.nciGold,
            trackColor = nciColors.borderSubtle
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .pointerInput(gameOver, won) {
                    detectTapGestures { offset ->
                        if (gameOver || won) return@detectTapGestures
                        val centerX = size.width / 2f
                        val distFromCenter = abs(offset.x - centerX) / (size.width / 2f)
                        if (distFromCenter < 0.2f) {
                            instability += 0.34f
                            sound.playWarning()
                        } else {
                            grainsRemoved += 1
                            instability = (instability + 0.06f + Random.nextFloat() * 0.05f).coerceAtMost(1f)
                            sound.playTick()
                        }
                        if (instability >= 1f) {
                            gameOver = true
                            sound.playWarning()
                        } else if (grainsRemoved >= targetGrains) {
                            won = true
                            val acc = ((1f - instability) * 100).toInt().coerceIn(25, 100)
                            onComplete(
                                TrainingResultData(
                                    score = acc,
                                    metricLabel = "Precisão $acc% ($grainsRemoved grãos)",
                                    responseType = if (acc >= 75) "PRECISAO_ALTA" else "CALIBRADO",
                                    summaryNote = "Palito mantido em pé com $acc% de precisão ($grainsRemoved grãos).",
                                    precisionPct = acc,
                                    respectedDelay = true
                                )
                            )
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sandTopY = h * 0.48f + (grainsRemoved * 4.dp.toPx())
                val path = Path().apply {
                    moveTo(w * 0.12f, h)
                    quadraticTo(w * 0.5f, sandTopY - 22.dp.toPx(), w * 0.88f, h)
                    close()
                }
                drawPath(path, color = nciColors.nciGold.copy(alpha = 0.28f))
                val tilt = if (gameOver) 68f else instability * 40f
                val base = Offset(w / 2f, sandTopY + 12.dp.toPx())
                val tip = Offset(base.x + tilt.dp.toPx(), base.y - 72.dp.toPx())
                drawLine(
                    color = if (gameOver) nciColors.impulso else nciColors.nciGoldGlow,
                    start = base,
                    end = tip,
                    strokeWidth = 7.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            if (gameOver || won) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (won) "Estabilidade mantida!" else "O palito caiu — desacelere",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (won) nciColors.success else nciColors.impulso
                    )
                }
            }
        }
        if (gameOver) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onComplete(
                            TrainingResultData(
                                score = (grainsRemoved * 4).coerceIn(15, 42),
                                metricLabel = "Caiu após $grainsRemoved grãos",
                                responseType = "QUEDA_PALITO",
                                summaryNote = "Palito caiu após $grainsRemoved/$targetGrains grãos por toque brusco.",
                                precisionPct = (grainsRemoved * 10).coerceIn(0, 60),
                                respectedDelay = false
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Registrar queda")
                }
                Button(
                    onClick = {
                        grainsRemoved = 0
                        instability = 0.08f
                        gameOver = false
                        won = false
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                ) {
                    Text("Tentar de novo", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
fun ReactionMsEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    // phase: 0=idle, 1=waiting(red), 2=ready(gold), 3=falseStart
    var phase by remember { mutableIntStateOf(0) }
    var startTimeMs by remember { mutableLongStateOf(0L) }
    var lastReactionMs by remember { mutableLongStateOf(0L) }
    var falseStartCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(phase) {
        if (phase == 1) {
            delay(Random.nextLong(1800L, 3800L))
            if (phase == 1) {
                startTimeMs = System.currentTimeMillis()
                phase = 2
                sound.playTick()
            }
        }
    }

    val boxColor = when (phase) {
        1 -> nciColors.impulsoContainer
        2 -> nciColors.nciGoldContainer
        3 -> nciColors.impulsoContainer
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = when (phase) {
        1 -> nciColors.impulso
        2 -> nciColors.nciGold
        3 -> nciColors.impulso
        else -> nciColors.borderSubtle
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Espere o painel ficar dourado antes de tocar. Tocar antes registra disparo impulsivo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable {
                    when (phase) {
                        0, 3 -> phase = 1
                        1 -> {
                            falseStartCount += 1
                            phase = 3
                            sound.playWarning()
                        }
                        2 -> {
                            lastReactionMs = System.currentTimeMillis() - startTimeMs
                            val ms = lastReactionMs.toInt()
                            // Melhor equilíbrio: rápido sem antecipar (<180ms suspeita chute)
                            val baseScore = when {
                                ms < 160 -> 55
                                ms <= 450 -> 96
                                ms <= 700 -> 86
                                ms <= 1000 -> 74
                                else -> 58
                            }
                            val adjustedScore = (baseScore - falseStartCount * 16).coerceIn(20, 100)
                            val responseType = if (falseStartCount > 0) "IMPULSO_ANTECIPADO" else "DELAY_RESPEITADO"
                            onComplete(
                                TrainingResultData(
                                    score = adjustedScore,
                                    metricLabel = if (falseStartCount > 0) "$ms ms ($falseStartCount antecip.)" else "$ms ms",
                                    responseType = responseType,
                                    summaryNote = if (falseStartCount > 0) {
                                        "Reação em $ms ms após $falseStartCount disparo(s) impulsivo(s)."
                                    } else {
                                        "Delay respeitado com tempo de reação de $ms ms."
                                    },
                                    reactionMs = ms,
                                    respectedDelay = falseStartCount == 0
                                )
                            )
                        }
                    }
                }
                .testTag("reaction_test_pad"),
            shape = RoundedCornerShape(22.dp),
            color = boxColor,
            border = BorderStroke(2.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (phase) {
                            0 -> "TOQUE PARA INICIAR"
                            1 -> "SEGURE O IMPULSO..."
                            2 -> "AGORA!"
                            else -> "IMPULSO ANTECIPADO"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = borderColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when (phase) {
                            3 -> "Você tocou antes ($falseStartCount×). Toque para repetir ou registre abaixo."
                            1 -> "Aguarde com respiração calma"
                            else -> "Cronômetro em milissegundos"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if (phase == 3) {
            Button(
                onClick = {
                    onComplete(
                        TrainingResultData(
                            score = 24,
                            metricLabel = "Impulso antecipado (${falseStartCount}×)",
                            responseType = "IMPULSO_ANTECIPADO",
                            summaryNote = "Não segurou o delay ($falseStartCount disparo(s) antes do sinal dourado).",
                            respectedDelay = false,
                            xpOverride = 10
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = nciColors.impulso,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Registrar resultado impulsivo")
            }
        }
    }
}

@Composable
fun BalanceSteadyEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val context = LocalContext.current
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var wobble by remember { mutableFloatStateOf(0f) }
    var peakWobble by remember { mutableFloatStateOf(0f) }
    val targetSeconds = 15

    DisposableEffect(running) {
        if (!running) return@DisposableEffect onDispose { }
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                val mag = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2])
                val delta = abs(mag - SensorManager.GRAVITY_EARTH)
                val w = (delta / 3.5f).coerceIn(0f, 1f)
                wobble = w
                if (w > peakWobble) peakWobble = w
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        elapsed = 0
        peakWobble = 0f
        while (elapsed < targetSeconds && running) {
            delay(1000L)
            elapsed += 1
            if (elapsed % 5 == 0) sound.playTick()
        }
        if (running) {
            running = false
            val stabilityPct = ((1f - peakWobble * 0.45f) * 100).toInt().coerceIn(45, 100)
            onComplete(
                TrainingResultData(
                    score = stabilityPct,
                    metricLabel = "Estabilidade $stabilityPct% ($elapsed s)",
                    responseType = if (stabilityPct >= 75) "PRECISAO_ALTA" else "CALIBRADO",
                    summaryNote = "Equilíbrio sustentado por $elapsed s com estabilidade de $stabilityPct%.",
                    precisionPct = stabilityPct,
                    respectedDelay = true
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Apoie-se em um pé com o celular na mão (ou sustente firme por $targetSeconds s).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .background(if (wobble > 0.55f) nciColors.impulsoContainer else nciColors.nciGoldContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${elapsed}/${targetSeconds}s",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (wobble > 0.55f) nciColors.impulso else nciColors.nciGold
            )
        }
        LinearProgressIndicator(
            progress = { (elapsed.toFloat() / targetSeconds).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = nciColors.nciGold,
            trackColor = nciColors.borderSubtle
        )
        Button(
            onClick = {
                sound.playTap()
                running = !running
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
        ) {
            Text(if (running) "Parar" else "Iniciar equilíbrio (${targetSeconds}s)", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
fun AbConflictEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var waitLeft by remember { mutableIntStateOf(5) }
    var unlocked by remember { mutableStateOf(false) }
    var prematureTaps by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (waitLeft > 0) {
            delay(1000L)
            waitLeft -= 1
            if (waitLeft > 0) sound.playTick()
        }
        unlocked = true
        sound.playBreathCue()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (unlocked) {
                "Janela aberta: escolha com serenidade."
            } else {
                "Aguarde ${waitLeft}s em silêncio antes de decidir entre A e B."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (unlocked) nciColors.success else nciColors.nciGold,
            textAlign = TextAlign.Center
        )
        if (prematureTaps > 0) {
            Text(
                text = "Tentativas antes dos 5s: $prematureTaps",
                style = MaterialTheme.typography.labelSmall,
                color = nciColors.impulso
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Opção A\n(Alívio agora)", "Opção B\n(Melhor amanhã)").forEach { label ->
                val isB = label.startsWith("Opção B")
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (!unlocked) {
                                prematureTaps += 1
                                sound.playWarning()
                            } else {
                                val base = if (isB) 96 else 52
                                val score = (base - prematureTaps * 12).coerceIn(20, 100)
                                onComplete(
                                    TrainingResultData(
                                        score = score,
                                        metricLabel = if (isB) "Opção B • ${if (prematureTaps == 0) "5s ok" else "$prematureTaps tent."}" else "Opção A • alívio",
                                        responseType = if (isB) "AB_ESCOLHEU_B" else "AB_ESCOLHEU_A",
                                        summaryNote = if (isB) {
                                            "Escolheu futuro (B) após espera de 5s ($prematureTaps tentativas prematuras)."
                                        } else {
                                            "Escolheu alívio imediato (A) mesmo após 5s."
                                        },
                                        respectedDelay = prematureTaps == 0
                                    )
                                )
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        !unlocked -> MaterialTheme.colorScheme.surfaceContainerLow
                        isB -> nciColors.nciGold
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = BorderStroke(1.dp, if (unlocked && isB) nciColors.nciGold else nciColors.borderSubtle)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (unlocked && isB) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SocialTestEngine(
    scenarios: List<SocialScenario>,
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var idx by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var aggressiveCount by remember { mutableIntStateOf(0) }
    var neutralCount by remember { mutableIntStateOf(0) }
    var conciliatoryCount by remember { mutableIntStateOf(0) }
    val scenario = scenarios.getOrNull(idx) ?: return

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Cenário ${idx + 1}/${scenarios.size}", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Text(scenario.prompt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
        }
        val opts = listOf(
            Triple("Agressiva", scenario.aggressive, nciColors.impulso),
            Triple("Neutra", scenario.neutral, nciColors.consciente),
            Triple("Conciliadora", scenario.conciliatory, nciColors.nciGold)
        )
        opts.forEach { (kind, text, color) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = feedback == null) {
                        when (kind) {
                            "Agressiva" -> { aggressiveCount += 1; sound.playWarning() }
                            "Neutra" -> { neutralCount += 1; sound.playTap() }
                            else -> { conciliatoryCount += 1; sound.playTap() }
                        }
                        feedback = "[$kind] ${scenario.insight}"
                    },
                shape = RoundedCornerShape(14.dp),
                color = color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(kind.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        if (feedback != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = nciColors.successContainer
            ) {
                Text(feedback ?: "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
            Button(
                onClick = {
                    if (idx < scenarios.lastIndex) {
                        idx += 1
                        feedback = null
                    } else {
                        val total = scenarios.size.coerceAtLeast(1)
                        val weightedScore = ((aggressiveCount * 22 + neutralCount * 80 + conciliatoryCount * 98) / total)
                        val dominantType = when {
                            aggressiveCount >= conciliatoryCount && aggressiveCount >= neutralCount && aggressiveCount > 0 -> "AGRESSIVA"
                            conciliatoryCount >= neutralCount -> "CONCILIADORA"
                            else -> "NEUTRA"
                        }
                        val note = "Agressiva: $aggressiveCount • Neutra: $neutralCount • Conciliadora: $conciliatoryCount"
                        onComplete(
                            TrainingResultData(
                                score = weightedScore.coerceIn(15, 100),
                                metricLabel = dominantType.lowercase().replaceFirstChar { it.uppercase() } + " ($weightedScore/100)",
                                responseType = dominantType,
                                summaryNote = note,
                                respectedDelay = aggressiveCount == 0
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text(if (idx < scenarios.lastIndex) "Próximo cenário" else "Concluir teste social", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
fun RewardDelayEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var waiting by remember { mutableStateOf(false) }
    var leftSec by remember { mutableIntStateOf(120) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(waiting) {
        if (!waiting) return@LaunchedEffect
        while (leftSec > 0 && waiting) {
            delay(1000L)
            leftSec -= 1
            if (leftSec % 30 == 0 && leftSec > 0) sound.playTick()
        }
        if (waiting && !done) {
            done = true
            waiting = false
            onComplete(
                TrainingResultData(
                    score = 98,
                    metricLabel = "Esperou 2 minutos",
                    responseType = "ESPEROU_2MIN",
                    summaryNote = "Resistiu ao impulso imediato e concluiu a espera de 2 minutos.",
                    respectedDelay = true,
                    xpOverride = 65
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Escolha real: pegar +15 XP agora (recompensa imediata) ou esperar 2 minutos de calma (+65 XP).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (waiting) {
            val mins = leftSec / 60
            val secs = leftSec % 60
            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(nciColors.nciGoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = nciColors.nciGold
                )
            }
            LinearProgressIndicator(
                progress = { ((120 - leftSec) / 120f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                color = nciColors.nciGold
            )
        }
        if (!done) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        done = true
                        waiting = false
                        sound.playWarning()
                        onComplete(
                            TrainingResultData(
                                score = 26,
                                metricLabel = "Recompensa imediata",
                                responseType = "RECOMPENSA_IMEDIATA",
                                summaryNote = "Preferiu a recompensa imediata em vez de aguardar os 2 minutos.",
                                respectedDelay = false,
                                xpOverride = 15
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) { Text("Agora (+15 XP)") }
                Button(
                    onClick = {
                        waiting = true
                        sound.playTap()
                    },
                    enabled = !waiting,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = nciColors.nciGold,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) { Text(if (waiting) "Aguardando..." else "Esperar 2m (+65)") }
            }
        }
    }
}

@Composable
fun CalmQuizEngine(
    items: List<TrainingQuizItem>,
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var idx by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var secLeft by remember(idx) { mutableIntStateOf(12) }
    var totalElapsedSec by remember { mutableIntStateOf(0) }
    val item = items.getOrNull(idx) ?: return

    LaunchedEffect(idx) {
        secLeft = 12
        while (secLeft > 0) {
            delay(1000L)
            secLeft -= 1
            totalElapsedSec += 1
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pergunta ${idx + 1}/${items.size}", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
            Text("Tempo: ${secLeft}s", style = MaterialTheme.typography.labelSmall, color = if (secLeft <= 4) nciColors.impulso else nciColors.consciente)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Text(item.question, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
        }
        Text("Dica de calma: ${item.calmTip}", style = MaterialTheme.typography.bodySmall, color = nciColors.nciGold)
        item.options.forEachIndexed { oIdx, opt ->
            Button(
                onClick = {
                    val isRight = oIdx == item.correctIndex
                    if (isRight) { correct += 1; sound.playTap() } else sound.playWarning()
                    if (idx < items.lastIndex) {
                        idx += 1
                    } else {
                        val acc = ((correct.toFloat() / items.size) * 100).toInt()
                        val avgSec = (totalElapsedSec.toFloat() / items.size).coerceAtLeast(1f)
                        onComplete(
                            TrainingResultData(
                                score = acc.coerceIn(15, 100),
                                metricLabel = "$correct/${items.size} acertos (${avgSec.toInt()}s/p)",
                                responseType = if (acc >= 75) "PRECISAO_ALTA" else "CALIBRADO",
                                summaryNote = "Acertou $correct de ${items.size} perguntas sob tempo (média ${avgSec.toInt()}s).",
                                precisionPct = acc,
                                respectedDelay = avgSec >= 2f
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(opt, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
            }
        }
    }
}

@Composable
fun SelfTestEngine(
    options: Pair<String, String>,
    explanation: String,
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var picked by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Qual costuma aparecer primeiro em você sob pressão?", style = MaterialTheme.typography.bodyLarge)
        listOf(options.first, options.second).forEachIndexed { idx, opt ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = picked == null) {
                        picked = opt
                        sound.playSuccess()
                        val rType = when {
                            opt.contains("corpo", ignoreCase = true) -> "AUTOTESTE_CORPO"
                            opt.contains("emoção", ignoreCase = true) || opt.contains("emoc", ignoreCase = true) -> "AUTOTESTE_EMOCAO"
                            opt.contains("cálculo", ignoreCase = true) -> "AUTOTESTE_LOGICO"
                            else -> "AUTOTESTE_SENTIMENTO"
                        }
                        onComplete(
                            TrainingResultData(
                                score = 85,
                                metricLabel = if (idx == 0) "Perfil A" else "Perfil B",
                                responseType = rType,
                                summaryNote = "Autoteste registrado: $opt.",
                                respectedDelay = true
                            )
                        )
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (picked == opt) nciColors.nciGoldContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (picked == opt) nciColors.nciGold else nciColors.borderSubtle)
            ) {
                Text(opt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            }
        }
        if (picked != null) {
            Surface(shape = RoundedCornerShape(14.dp), color = nciColors.successContainer) {
                Text(explanation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp))
            }
        }
    }
}

@Composable
fun PrecisionHoldEngine(
    sound: SoundManager,
    onComplete: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    var goodRhythm by remember { mutableIntStateOf(0) }
    var totalDeltaMs by remember { mutableLongStateOf(0L) }
    val goal = 6

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Toque no núcleo dourado no ritmo exato de 1 toque a cada 2 segundos ($taps/$goal).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(nciColors.nciGoldContainer)
                .clickable {
                    val now = System.currentTimeMillis()
                    if (lastTap > 0L) {
                        val diff = now - lastTap
                        totalDeltaMs += diff
                        if (diff in 1500L..2600L) goodRhythm += 1
                    } else {
                        goodRhythm += 1
                    }
                    lastTap = now
                    taps += 1
                    sound.playTick()
                    if (taps >= goal) {
                        val acc = ((goodRhythm.toFloat() / goal) * 100).toInt().coerceIn(25, 100)
                        val avgMs = if (goal > 1) (totalDeltaMs / (goal - 1)).toInt() else 0
                        onComplete(
                            TrainingResultData(
                                score = acc,
                                metricLabel = "Ritmo $acc% (méd. ${avgMs}ms)",
                                responseType = if (acc >= 75) "PRECISAO_ALTA" else "DELAY_NAO_RESPEITADO",
                                summaryNote = "Precisão rítmica de $acc% (intervalo médio ${avgMs} ms, meta 2000 ms).",
                                reactionMs = avgMs,
                                precisionPct = acc,
                                respectedDelay = avgMs >= 1450
                            )
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$taps / $goal",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = nciColors.nciGold
            )
        }
    }
}
