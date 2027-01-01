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
import com.example.ui.theme.NciThemeTokens
import kotlinx.coroutines.delay

@Composable
fun CountdownStepsEngine(
    training: TrainingItem,
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val steps = training.steps
    var currentIndex by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var remaining by remember(currentIndex) {
        mutableIntStateOf(steps.getOrNull(currentIndex)?.seconds ?: 3)
    }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running, currentIndex, finished) {
        if (!running || finished) return@LaunchedEffect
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
            finished = true
            running = false
            onComplete(100, "${steps.size} passos concluídos")
        }
    }

    val currentStep = steps.getOrNull(currentIndex)
    val totalSteps = steps.size.coerceAtLeast(1)
    val progress = if (finished) 1f else currentIndex.toFloat() / totalSteps.toFloat()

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
        Text(
            text = if (finished) "Protocolo concluído!" else "Passo ${currentIndex + 1} de ${steps.size}",
            style = MaterialTheme.typography.labelSmall,
            color = if (finished) nciColors.success else nciColors.nciGold
        )
        if (currentStep != null && !finished) {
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
        if (!finished) {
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
                        if (currentIndex < steps.lastIndex) {
                            currentIndex += 1
                            running = true
                        } else {
                            finished = true
                            running = false
                            onComplete(100, "${steps.size} passos concluídos")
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
    onComplete: (score: Int, metric: String) -> Unit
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
            for (s in 4 downTo 1) { countdown = s; delay(1000L) }

            phaseLabel = "Segure em silêncio"
            for (s in 2 downTo 1) { countdown = s; delay(1000L) }

            phaseLabel = "Solte o ar longo"
            phaseTarget = 0.42f
            sound.playTick()
            for (s in 4 downTo 1) { countdown = s; delay(1000L) }

            cyclesDone += 1
        }
        if (running) {
            running = false
            phaseLabel = "Ciclo concluído com serenidade"
            onComplete(100, "$targetCycles ciclos de calma")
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
            modifier = Modifier
                .size(210.dp),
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
    }
}

@Composable
fun BodyChecklistEngine(
    items: List<String>,
    sound: SoundManager,
    onComplete: (score: Int, metric: String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val checkedStates = remember(items) { mutableStateListOf(*Array(items.size) { false }) }
    var resultShown by remember { mutableStateOf(false) }
    val tensionCount = checkedStates.count { it }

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
                    .clickable {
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
                            checkedStates[idx] = it
                            sound.playTap()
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
        if (resultShown) {
            val isLocked = tensionCount >= 2
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isLocked) nciColors.impulsoContainer else nciColors.successContainer
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isLocked) "Corpo TRAVA ($tensionCount sinais)" else "Corpo FLUI ($tensionCount sinal)",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isLocked) nciColors.impulso else nciColors.success
                    )
                    Text(
                        text = if (isLocked) {
                            "Regra do método: não decida agora. Respire, descanse e reavalie após a pausa."
                        } else {
                            "Baixa tensão corporal detectada. Você pode seguir checando os fatos com lucidez."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            Button(
                onClick = {
                    resultShown = true
                    val label = if (tensionCount >= 2) "TRAVA ($tensionCount sinais)" else "FLUI ($tensionCount)"
                    onComplete(100, label)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = nciColors.nciGold,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Avaliar Trava ou Flui")
            }
        }
    }
}
