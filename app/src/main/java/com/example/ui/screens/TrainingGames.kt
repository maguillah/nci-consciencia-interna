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
import com.example.ui.theme.NciThemeTokens
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun SandpileStickGame(
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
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
                            val acc = ((1f - instability) * 100).toInt().coerceIn(20, 100)
                            onComplete(acc, "Precisão $acc% ($grainsRemoved grãos)")
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val sandTopY = h * 0.48f + (grainsRemoved * 4.dp.toPx())
                // Sand mound
                val path = Path().apply {
                    moveTo(w * 0.12f, h)
                    quadraticTo(w * 0.5f, sandTopY - 22.dp.toPx(), w * 0.88f, h)
                    close()
                }
                drawPath(path, color = nciColors.nciGold.copy(alpha = 0.28f))
                // Stick tilting according to instability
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
            Button(
                onClick = {
                    grainsRemoved = 0
                    instability = 0.08f
                    gameOver = false
                    won = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text("Tentar novamente", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
fun ReactionMsEngine(
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    // phase: 0=idle, 1=waiting(red), 2=ready(gold), 3=result
    var phase by remember { mutableIntStateOf(0) }
    var startTimeMs by remember { mutableLongStateOf(0L) }
    var lastReactionMs by remember { mutableLongStateOf(0L) }
    var falseStart by remember { mutableStateOf(false) }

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
        3 -> if (falseStart) nciColors.impulsoContainer else nciColors.successContainer
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = when (phase) {
        1 -> nciColors.impulso
        2 -> nciColors.nciGold
        3 -> if (falseStart) nciColors.impulso else nciColors.success
        else -> nciColors.borderSubtle
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Espere o painel ficar dourado antes de tocar. Tocar antes mede o disparo impulsivo.",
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
                        0, 3 -> {
                            falseStart = false
                            phase = 1
                        }
                        1 -> {
                            falseStart = true
                            phase = 3
                            sound.playWarning()
                        }
                        2 -> {
                            lastReactionMs = System.currentTimeMillis() - startTimeMs
                            phase = 3
                            val score = (100 - ((lastReactionMs - 250).coerceAtLeast(0) / 10)).toInt().coerceIn(30, 100)
                            onComplete(score, "$lastReactionMs ms")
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
                        text = when {
                            phase == 0 -> "TOQUE PARA INICIAR"
                            phase == 1 -> "SEGURE O IMPULSO..."
                            phase == 2 -> "AGORA!"
                            falseStart -> "IMPULSO ANTECIPADO"
                            else -> "$lastReactionMs ms"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = borderColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when {
                            phase == 3 && falseStart -> "Você reagiu antes do sinal dourado. Toque para repetir."
                            phase == 3 -> "Tempo calibrado registrado! Toque para testar de novo."
                            phase == 1 -> "Aguarde com respiração calma"
                            else -> "Cronômetro em milissegundos"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun BalanceSteadyEngine(
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val context = LocalContext.current
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var wobble by remember { mutableFloatStateOf(0f) }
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
                wobble = (delta / 3.5f).coerceIn(0f, 1f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        elapsed = 0
        while (elapsed < targetSeconds && running) {
            delay(1000L)
            elapsed += 1
            if (elapsed % 5 == 0) sound.playTick()
        }
        if (running) {
            running = false
            val score = ((1f - wobble * 0.4f) * 100).toInt().coerceIn(60, 100)
            onComplete(score, "Estabilidade $elapsed s")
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
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var waitLeft by remember { mutableIntStateOf(5) }
    var unlocked by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<String?>(null) }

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
            text = if (unlocked) "Janela aberta: escolha com serenidade." else "Aguarde ${waitLeft}s em silêncio antes de decidir entre A e B.",
            style = MaterialTheme.typography.bodyMedium,
            color = if (unlocked) nciColors.success else nciColors.nciGold,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Opção A\n(Alívio agora)", "Opção B\n(Melhor amanhã)").forEach { label ->
                Button(
                    onClick = {
                        chosen = label
                        val score = if (label.startsWith("Opção B")) 100 else 75
                        onComplete(score, if (label.startsWith("Opção B")) "Escolheu B após 5s" else "Escolheu A após 5s")
                    },
                    enabled = unlocked && chosen == null,
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (label.startsWith("Opção B")) nciColors.nciGold else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (label.startsWith("Opção B")) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(label, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun SocialTestEngine(
    scenarios: List<SocialScenario>,
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var idx by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var nciPoints by remember { mutableIntStateOf(0) }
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
                        if (kind == "Agressiva") sound.playWarning() else { nciPoints += 1; sound.playTap() }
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
                        val score = ((nciPoints.toFloat() / scenarios.size) * 100).toInt()
                        onComplete(score, "$nciPoints/${scenarios.size} reguladas")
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
    onComplete: (score: Int, metric: String, xpOverride: Int) -> Unit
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
            onComplete(100, "Aguardou 2 minutos", 65)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Escolha real: receber +15 XP imediatamente ou sustentar 2 minutos de calma e ganhar +65 XP.",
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
                        onComplete(40, "Escolheu agora (+15 XP)", 15)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface)
                ) { Text("Agora (+15 XP)") }
                Button(
                    onClick = {
                        waiting = true
                        sound.playTap()
                    },
                    enabled = !waiting,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) { Text(if (waiting) "Aguardando..." else "Esperar 2m (+65)") }
            }
        }
    }
}

@Composable
fun CalmQuizEngine(
    items: List<TrainingQuizItem>,
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var idx by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var secLeft by remember(idx) { mutableIntStateOf(12) }
    val item = items.getOrNull(idx) ?: return

    LaunchedEffect(idx) {
        secLeft = 12
        while (secLeft > 0) {
            delay(1000L)
            secLeft -= 1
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
                        val score = ((correct.toFloat() / items.size) * 100).toInt()
                        onComplete(score, "$correct/${items.size} acertos")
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
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var picked by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Qual costuma aparecer primeiro em você sob pressão?", style = MaterialTheme.typography.bodyLarge)
        listOf(options.first, options.second).forEach { opt ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = picked == null) {
                        picked = opt
                        sound.playSuccess()
                        onComplete(100, opt.take(22))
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
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    var goodRhythm by remember { mutableIntStateOf(0) }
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
                        if (diff in 1400L..2800L) goodRhythm += 1
                    } else {
                        goodRhythm += 1
                    }
                    lastTap = now
                    taps += 1
                    sound.playTick()
                    if (taps >= goal) {
                        val acc = ((goodRhythm.toFloat() / goal) * 100).toInt().coerceIn(30, 100)
                        onComplete(acc, "Ritmo $acc%")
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
