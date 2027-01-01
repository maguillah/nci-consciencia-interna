package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.audio.SoundManager
import com.example.data.content.PracticalGamesRepository
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.AgeGroup
import com.example.data.model.GameDifficulty
import com.example.data.model.LastTrainingImpact
import com.example.data.model.PracticalGameCategory
import com.example.data.model.PracticalGameItem
import com.example.data.model.TrainingResultData
import com.example.ui.theme.NciThemeTokens
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun PracticalGamesSection(
    activeAgeGroup: AgeGroup,
    records: List<TrainingRecordEntity>,
    sound: SoundManager,
    externalOpenGame: PracticalGameItem? = null,
    onConsumeExternalGame: () -> Unit = {},
    onOpenAnalysis: () -> Unit,
    onGameResult: (PracticalGameItem, TrainingResultData, (LastTrainingImpact) -> Unit) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var activeGame by remember(externalOpenGame) { mutableStateOf(externalOpenGame) }
    var selectedDifficulty by remember { mutableStateOf(GameDifficulty.MEDIO) }
    var selectedCategory by remember { mutableStateOf<PracticalGameCategory?>(null) }
    var showAllAges by remember { mutableStateOf(false) }

    val latestByGame = remember(records) {
        records.filter { it.trainingId >= 100 }
            .groupBy { it.trainingId }
            .mapValues { (_, list) -> list.maxByOrNull { it.completedAt } }
    }

    AnimatedContent(targetState = activeGame, label = "practical_game_switch") { game ->
        if (game != null) {
            PracticalGamePlayer(
                game = game,
                difficulty = selectedDifficulty,
                sound = sound,
                lastRecord = latestByGame[game.id],
                onBack = {
                    activeGame = null
                    onConsumeExternalGame()
                },
                onOpenAnalysis = {
                    activeGame = null
                    onConsumeExternalGame()
                    onOpenAnalysis()
                },
                onSubmitResult = { result, onImpactReady ->
                    onGameResult(game, result, onImpactReady)
                }
            )
        } else {
            val baseList = remember(activeAgeGroup, showAllAges) {
                if (showAllAges) PracticalGamesRepository.all
                else PracticalGamesRepository.gamesFor(activeAgeGroup)
            }
            val filtered = remember(baseList, selectedCategory) {
                baseList.filter { selectedCategory == null || it.category == selectedCategory }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Jogos Práticos do NCI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Faixa ativa: ${activeAgeGroup.label} (${activeAgeGroup.phaseTitle}) • Cada rodada varia e avalia seu comportamento real.",
                            style = MaterialTheme.typography.bodySmall,
                            color = nciColors.nciGold
                        )
                    }
                }

                // Seletor de dificuldade (Fácil / Médio / Difícil)
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, nciColors.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Dificuldade dos jogos", style = MaterialTheme.typography.labelLarge)
                                FilterChip(
                                    selected = showAllAges,
                                    onClick = { showAllAges = !showAllAges },
                                    label = { Text(if (showAllAges) "Todas idades" else "Só ${activeAgeGroup.label}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = nciColors.conscienteContainer,
                                        selectedLabelColor = nciColors.consciente
                                    )
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameDifficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = selectedDifficulty == diff,
                                        onClick = { selectedDifficulty = diff },
                                        label = { Text(diff.label) },
                                        modifier = Modifier.testTag("game_diff_${diff.key.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = nciColors.nciGoldContainer,
                                            selectedLabelColor = nciColors.nciGold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Filtros por categoria
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todos (${baseList.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = nciColors.nciGoldContainer,
                                selectedLabelColor = nciColors.nciGold
                            )
                        )
                        PracticalGameCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text(cat.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = nciColors.nciGoldContainer,
                                    selectedLabelColor = nciColors.nciGold
                                )
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { item ->
                    val lastRec = latestByGame[item.id]
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                sound.playTap()
                                activeGame = item
                            }
                            .testTag("game_card_${item.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (lastRec != null) nciColors.success.copy(alpha = 0.45f) else nciColors.borderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SportsEsports,
                                contentDescription = item.title,
                                tint = nciColors.nciGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = nciColors.nciGoldContainer
                                    ) {
                                        Text(
                                            text = item.code,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = nciColors.nciGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${item.category.shortLabel} • ${item.ageGroup.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    item.shortDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (lastRec != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Último: ${lastRec.score}/100 • ${lastRec.metricLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = nciColors.success
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (lastRec != null) Icons.Outlined.CheckCircle else Icons.Outlined.PlayArrow,
                                contentDescription = "Jogar",
                                tint = if (lastRec != null) nciColors.success else nciColors.nciGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun PracticalGamePlayer(
    game: PracticalGameItem,
    difficulty: GameDifficulty,
    sound: SoundManager,
    lastRecord: TrainingRecordEntity?,
    onBack: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onSubmitResult: (TrainingResultData, (LastTrainingImpact) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val nciColors = NciThemeTokens.colors
    var attemptNonce by remember(game.id) { mutableIntStateOf(0) }
    var impact by remember(game.id, attemptNonce) { mutableStateOf<LastTrainingImpact?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                text = "${game.code} • ${game.ageGroup.label} • ${difficulty.label}",
                style = MaterialTheme.typography.labelMedium,
                color = nciColors.nciGold
            )
        }

        Column {
            Text(game.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                game.shortDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (lastRecord != null && impact == null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Último registro: ${lastRecord.score}/100 (${lastRecord.metricLabel})",
                    style = MaterialTheme.typography.labelSmall,
                    color = nciColors.success
                )
            }
        }

        val currentImpact = impact
        if (currentImpact != null) {
            PostTrainingImpactView(
                impact = currentImpact,
                currentState = currentImpact.newOverallState,
                onRetry = { attemptNonce += 1 },
                onOpenAnalysis = onOpenAnalysis,
                onBackToList = onBack
            )
        } else {
            val callback: (TrainingResultData) -> Unit = { res ->
                onSubmitResult(res) { ready -> impact = ready }
            }
            when {
                game.isCanvasReaction -> GoNoGoReactionGameEngine(
                    game = game,
                    difficulty = difficulty,
                    attemptKey = attemptNonce,
                    sound = sound,
                    onFinish = callback
                )
                game.isCanvasPrecision -> MovingTargetPrecisionEngine(
                    game = game,
                    difficulty = difficulty,
                    attemptKey = attemptNonce,
                    sound = sound,
                    onFinish = callback
                )
                else -> ScenarioTimedGameEngine(
                    game = game,
                    difficulty = difficulty,
                    attemptKey = attemptNonce,
                    sound = sound,
                    onFinish = callback
                )
            }
        }
    }
}

/**
 * Jogo Go/No-Go + Stop-Signal: mede tempo de reação (ms), autocontrole e impulsividade real.
 */
@Composable
private fun GoNoGoReactionGameEngine(
    game: PracticalGameItem,
    difficulty: GameDifficulty,
    attemptKey: Int,
    sound: SoundManager,
    onFinish: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val totalRounds = difficulty.rounds + 1

    var started by remember(attemptKey) { mutableStateOf(false) }
    var roundIndex by remember(attemptKey) { mutableIntStateOf(0) }
    // phase: "WAIT", "GO", "NO_GO", "ROUND_DONE"
    var phase by remember(attemptKey) { mutableStateOf("WAIT") }
    var signalStartMs by remember(attemptKey) { mutableLongStateOf(0L) }
    var feedback by remember(attemptKey) { mutableStateOf("Aguarde o sinal dourado. Se aparecer VERMELHO, NÃO toque!") }

    val reactionTimes = remember(attemptKey) { mutableStateListOf<Int>() }
    var impulsiveTaps by remember(attemptKey) { mutableIntStateOf(0) }
    var goCorrect by remember(attemptKey) { mutableIntStateOf(0) }
    var noGoHeld by remember(attemptKey) { mutableIntStateOf(0) }

    val roundPlan = remember(attemptKey, difficulty) {
        val list = mutableListOf(true, true, false)
        while (list.size < totalRounds) {
            list.add(Random.nextBoolean())
        }
        list.shuffled()
    }

    LaunchedEffect(started, roundIndex, attemptKey) {
        if (!started || roundIndex >= totalRounds) return@LaunchedEffect
        phase = "WAIT"
        val waitMs = (900L + Random.nextLong(1100L)).coerceAtLeast(500L)
        delay((waitMs / difficulty.speedMultiplier).toLong().coerceAtLeast(450L))
        val isGo = roundPlan[roundIndex]
        signalStartMs = System.currentTimeMillis()
        phase = if (isGo) "GO" else "NO_GO"
        if (isGo) sound.playTick() else sound.playBreathCue()

        val windowMs = (1600L / difficulty.speedMultiplier).toLong().coerceAtLeast(850L)
        delay(windowMs)

        if (phase == "NO_GO") {
            noGoHeld += 1
            feedback = "Ótimo freio! Segurou no alerta vermelho."
            sound.playSuccess()
            phase = "ROUND_DONE"
            delay(650L)
            roundIndex += 1
        } else if (phase == "GO") {
            feedback = "Tempo esgotado no sinal dourado — mantenha atenção."
            sound.playWarning()
            phase = "ROUND_DONE"
            delay(650L)
            roundIndex += 1
        }
    }

    LaunchedEffect(roundIndex, started) {
        if (started && roundIndex >= totalRounds) {
            val avgMs = if (reactionTimes.isEmpty()) -1 else reactionTimes.average().roundToInt()
            val goTotal = roundPlan.count { it }.coerceAtLeast(1)
            val noGoTotal = roundPlan.count { !it }.coerceAtLeast(1)
            val goAcc = (goCorrect * 100) / goTotal
            val holdAcc = (noGoHeld * 100) / noGoTotal
            val rawScore = ((goAcc * 0.45f) + (holdAcc * 0.55f) - (impulsiveTaps * 12)).roundToInt().coerceIn(10, 100)
            val impulsivity = (impulsiveTaps * 28 + (100 - holdAcc) / 2).coerceIn(5, 100)
            val resp = if (impulsiveTaps == 0 && rawScore >= 70) "GONOGO_CONTROLE" else "GONOGO_IMPULSIVO"
            val outcome = if (rawScore >= 65) "ACERTO" else "ARREPENDIMENTO"
            val msPart = if (avgMs > 0) "${avgMs} ms" else "sem clique GO"
            onFinish(
                TrainingResultData(
                    score = rawScore,
                    metricLabel = "$msPart • $impulsiveTaps erro(s) impulsivo(s)",
                    responseType = resp,
                    summaryNote = "Acertou $goCorrect/$goTotal sinais dourados e segurou $noGoHeld/$noGoTotal alertas vermelhos ($msPart).",
                    reactionMs = avgMs,
                    precisionPct = ((goCorrect + noGoHeld) * 100) / totalRounds,
                    respectedDelay = impulsiveTaps == 0,
                    ageGroupKey = game.ageGroup.key,
                    difficultyKey = difficulty.key,
                    sourceType = "JOGO",
                    impulsivityScore = impulsivity,
                    choiceType = if (impulsiveTaps == 0) "CALMA" else "IMEDIATA",
                    decisionOutcome = outcome
                )
            )
        }
    }

    val boxColor = when (phase) {
        "GO" -> nciColors.nciGold
        "NO_GO" -> nciColors.impulso
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val boxLabel = when {
        !started -> "Toque em Iniciar"
        phase == "GO" -> "AGORA! TOQUE"
        phase == "NO_GO" -> "PARE! NÃO TOQUE"
        phase == "ROUND_DONE" -> "Próxima rodada..."
        else -> "Aguarde..."
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (started && roundIndex < totalRounds) {
            LinearProgressIndicator(
                progress = { (roundIndex.toFloat() / totalRounds).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                color = nciColors.nciGold
            )
            Text(
                "Rodada ${roundIndex + 1}/$totalRounds • Impulsos: $impulsiveTaps",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(boxColor)
                .clickable(enabled = started && phase != "ROUND_DONE") {
                    when (phase) {
                        "GO" -> {
                            val elapsed = (System.currentTimeMillis() - signalStartMs).toInt().coerceAtLeast(80)
                            reactionTimes.add(elapsed)
                            goCorrect += 1
                            feedback = "Reação controlada em $elapsed ms!"
                            sound.playSuccess()
                            phase = "ROUND_DONE"
                            roundIndex += 1
                        }
                        "NO_GO" -> {
                            impulsiveTaps += 1
                            feedback = "Disparo impulsivo no vermelho! Respire e aguarde."
                            sound.playWarning()
                            phase = "ROUND_DONE"
                            roundIndex += 1
                        }
                        "WAIT" -> {
                            impulsiveTaps += 1
                            feedback = "Antecipou antes do sinal! Segure o dedo."
                            sound.playWarning()
                        }
                    }
                }
                .testTag("gonogo_pad"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = boxLabel,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (phase == "GO" || phase == "NO_GO") Color.White else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }

        Text(feedback, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (!started) {
            Button(
                onClick = {
                    sound.playTap()
                    started = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_gonogo_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text("Iniciar desafio Go/No-Go", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

/**
 * Jogo de Precisão e Controle Motor: alvo móvel animado em Canvas medindo precisão (%) e constância.
 */
@Composable
private fun MovingTargetPrecisionEngine(
    game: PracticalGameItem,
    difficulty: GameDifficulty,
    attemptKey: Int,
    sound: SoundManager,
    onFinish: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val targetTaps = difficulty.rounds + 2

    var started by remember(attemptKey) { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var targetX by remember(attemptKey) { mutableFloatStateOf(0.5f) }
    var targetY by remember(attemptKey) { mutableFloatStateOf(0.5f) }
    var vx by remember(attemptKey) { mutableFloatStateOf(0.012f * difficulty.speedMultiplier) }
    var vy by remember(attemptKey) { mutableFloatStateOf(0.009f * difficulty.speedMultiplier) }
    var hits by remember(attemptKey) { mutableIntStateOf(0) }
    var misses by remember(attemptKey) { mutableIntStateOf(0) }
    val distances = remember(attemptKey) { mutableStateListOf<Float>() }

    LaunchedEffect(started, attemptKey) {
        while (started && (hits + misses) < targetTaps) {
            targetX += vx
            targetY += vy
            if (targetX < 0.14f || targetX > 0.86f) vx = -vx
            if (targetY < 0.16f || targetY > 0.84f) vy = -vy
            delay(16L)
        }
    }

    LaunchedEffect(hits, misses, started) {
        if (started && (hits + misses) >= targetTaps) {
            val acc = ((hits * 100f) / targetTaps).roundToInt().coerceIn(0, 100)
            val avgDistBonus = if (distances.isEmpty()) 0 else {
                val mean = distances.average().toFloat()
                ((1f - mean.coerceIn(0f, 1f)) * 20f).roundToInt()
            }
            val score = (acc * 0.85f + avgDistBonus).roundToInt().coerceIn(10, 100)
            val impulsivity = (misses * 22).coerceIn(5, 95)
            onFinish(
                TrainingResultData(
                    score = score,
                    metricLabel = "$hits/$targetTaps acertos ($acc% precisão)",
                    responseType = "PRECISAO_JOGO",
                    summaryNote = "Precisão motora de $acc% em velocidade ${difficulty.label} com $misses clique(s) fora do alvo.",
                    precisionPct = acc,
                    respectedDelay = misses <= 1,
                    ageGroupKey = game.ageGroup.key,
                    difficultyKey = difficulty.key,
                    sourceType = "JOGO",
                    impulsivityScore = impulsivity,
                    choiceType = if (acc >= 75) "CALMA" else "IMEDIATA",
                    decisionOutcome = if (acc >= 65) "ACERTO" else "ARREPENDIMENTO"
                )
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (!started) "Acompanhe o alvo dourado e toque com precisão quando estiver seguro ($targetTaps toques)."
            else "Toques: ${hits + misses}/$targetTaps • Acertos: $hits • Erros: $misses",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .onSizeChanged { canvasSize = it }
                .pointerInput(started, targetX, targetY) {
                    detectTapGestures { tapOffset ->
                        if (!started || (hits + misses) >= targetTaps) return@detectTapGestures
                        val cx = targetX * canvasSize.width
                        val cy = targetY * canvasSize.height
                        val dist = hypot(tapOffset.x - cx, tapOffset.y - cy)
                        val hitRadius = (canvasSize.width * (0.14f / difficulty.speedMultiplier.coerceAtLeast(0.8f)))
                            .coerceIn(42f, 95f)
                        distances.add((dist / (canvasSize.width * 0.25f)).coerceIn(0f, 1f))
                        if (dist <= hitRadius) {
                            hits += 1
                            sound.playSuccess()
                        } else {
                            misses += 1
                            sound.playWarning()
                        }
                        // Leve variação de direção após cada toque
                        vx = (if (Random.nextBoolean()) 1 else -1) * (0.008f + Random.nextFloat() * 0.009f) * difficulty.speedMultiplier
                        vy = (if (Random.nextBoolean()) 1 else -1) * (0.007f + Random.nextFloat() * 0.008f) * difficulty.speedMultiplier
                    }
                }
                .testTag("precision_canvas")
        ) {
            val center = Offset(targetX * size.width, targetY * size.height)
            val outerR = (size.width * (0.12f / difficulty.speedMultiplier.coerceAtLeast(0.8f))).coerceIn(28f, 52f)
            drawCircle(color = nciColors.nciGold.copy(alpha = 0.22f), radius = outerR * 1.35f, center = center)
            drawCircle(color = nciColors.nciGold, radius = outerR, center = center)
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = outerR * 0.35f, center = center)
        }

        if (!started) {
            Button(
                onClick = {
                    sound.playTap()
                    started = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_precision_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text("Iniciar controle motor", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

/**
 * Motor de cenários com cronômetro regressivo e variação aleatória:
 * Escolha sob Pressão, Corpo & Emoção (Trava/Flui), Jogos Sociais e Jogos de Coragem.
 */
@Composable
private fun ScenarioTimedGameEngine(
    game: PracticalGameItem,
    difficulty: GameDifficulty,
    attemptKey: Int,
    sound: SoundManager,
    onFinish: (TrainingResultData) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val scenarios = remember(game.id, attemptKey) {
        game.scenarios.shuffled()
    }
    var idx by remember(attemptKey) { mutableIntStateOf(0) }
    var timeLeft by remember(attemptKey, idx) { mutableIntStateOf(difficulty.decisionSeconds) }
    var startMs by remember(attemptKey, idx) { mutableLongStateOf(System.currentTimeMillis()) }
    var lastFeedback by remember(attemptKey) { mutableStateOf<String?>(null) }

    val scores = remember(attemptKey) { mutableStateListOf<Int>() }
    val impulsivities = remember(attemptKey) { mutableStateListOf<Int>() }
    val reactions = remember(attemptKey) { mutableStateListOf<Int>() }
    val chosenTypes = remember(attemptKey) { mutableStateListOf<String>() }
    var regretCount by remember(attemptKey) { mutableIntStateOf(0) }

    val activeScenario = scenarios.getOrNull(idx)

    LaunchedEffect(idx, lastFeedback, attemptKey) {
        if (activeScenario == null || lastFeedback != null) return@LaunchedEffect
        timeLeft = difficulty.decisionSeconds
        startMs = System.currentTimeMillis()
        while (timeLeft > 0 && lastFeedback == null) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft <= 2 && timeLeft > 0) sound.playTick()
        }
        if (timeLeft == 0 && lastFeedback == null) {
            scores.add(35)
            impulsivities.add(60)
            reactions.add(difficulty.decisionSeconds * 1000)
            chosenTypes.add("TRAVOU")
            regretCount += 1
            sound.playWarning()
            lastFeedback = "Tempo esgotado! Hesitar demais sob pressão também custa oportunidades."
        }
    }

    if (activeScenario == null) {
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Situação ${idx + 1}/${scenarios.size}",
                style = MaterialTheme.typography.labelLarge,
                color = nciColors.nciGold
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (timeLeft <= 3) nciColors.impulsoContainer else nciColors.conscienteContainer
            ) {
                Text(
                    text = "${timeLeft}s",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (timeLeft <= 3) nciColors.impulso else nciColors.consciente,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (timeLeft.toFloat() / difficulty.decisionSeconds).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
            color = if (timeLeft <= 3) nciColors.impulso else nciColors.nciGold
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(activeScenario.context, style = MaterialTheme.typography.titleMedium)
                if (activeScenario.bodyCue.isNotBlank() || activeScenario.emotionLabel.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (activeScenario.bodyCue.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = nciColors.conscienteContainer) {
                                Text(
                                    "Corpo: ${activeScenario.bodyCue}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nciColors.consciente,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (activeScenario.emotionLabel.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(8.dp), color = nciColors.impulsoContainer) {
                                Text(
                                    "Emoção: ${activeScenario.emotionLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nciColors.impulso,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (lastFeedback == null) {
            val shuffledOptions = remember(activeScenario) { activeScenario.options.shuffled() }
            shuffledOptions.forEachIndexed { optIdx, opt ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(150)
                            reactions.add(elapsed)
                            scores.add(opt.score)
                            impulsivities.add(opt.impulsivity)
                            chosenTypes.add(opt.choiceType)
                            if (opt.isRegretRisk) regretCount += 1
                            if (opt.score >= 70) sound.playSuccess() else sound.playWarning()
                            lastFeedback = opt.feedback
                        }
                        .testTag("game_option_$optIdx"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, nciColors.borderSubtle)
                ) {
                    Text(
                        text = opt.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = nciColors.nciGoldContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = lastFeedback ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Button(
                onClick = {
                    if (idx + 1 < scenarios.size) {
                        lastFeedback = null
                        idx += 1
                    } else {
                        val avgScore = scores.average().roundToInt().coerceIn(0, 100)
                        val avgImp = impulsivities.average().roundToInt().coerceIn(0, 100)
                        val avgMs = reactions.average().roundToInt()
                        val mainChoice = chosenTypes.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: "CALMA"
                        val outcome = if (regretCount == 0 && avgScore >= 65) "ACERTO" else "ARREPENDIMENTO"
                        onFinish(
                            TrainingResultData(
                                score = avgScore,
                                metricLabel = "${avgScore}/100 • ${avgMs} ms médio • $regretCount risco(s)",
                                responseType = mainChoice,
                                summaryNote = "Média de $avgScore/100 em ${scenarios.size} situação(ões) (${game.ageGroup.label}). Impulsividade média: $avgImp/100.",
                                reactionMs = avgMs,
                                precisionPct = (((scenarios.size - regretCount) * 100) / scenarios.size).coerceIn(0, 100),
                                respectedDelay = avgImp <= 45,
                                ageGroupKey = game.ageGroup.key,
                                difficultyKey = difficulty.key,
                                sourceType = "JOGO",
                                impulsivityScore = avgImp,
                                choiceType = mainChoice,
                                decisionOutcome = outcome
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("game_next_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text(
                    text = if (idx + 1 < scenarios.size) "Próxima situação" else "Ver resultado final",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
