package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundManager
import com.example.data.NciAnalyzer
import com.example.data.content.AgeTrainingAdapter
import com.example.data.content.TrainingsRepository
import com.example.data.db.ProgramDayEntity
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.AgeGroup
import com.example.data.model.LastTrainingImpact
import com.example.data.model.NciAnalysisReport
import com.example.data.model.PracticalGameItem
import com.example.data.model.TrainingCategory
import com.example.data.model.TrainingEngine
import com.example.data.model.TrainingItem
import com.example.data.model.TrainingResultData
import com.example.ui.theme.NciThemeTokens

enum class TrainingsSubTab(val label: String) {
    LIST("Treinos"),
    GAMES("Jogos"),
    ANALYSIS("Estado do NCI"),
    HISTORY("Histórico")
}

@Composable
fun TrainingsScreen(
    activeAgeGroup: AgeGroup = AgeGroup.ADULTO,
    records: List<TrainingRecordEntity>,
    analysis: NciAnalysisReport,
    programDays: Map<Int, ProgramDayEntity>,
    currentStreak: Int,
    sound: SoundManager,
    activeSubTab: TrainingsSubTab = TrainingsSubTab.LIST,
    onSubTabChange: (TrainingsSubTab) -> Unit = {},
    externalOpenTraining: TrainingItem? = null,
    onConsumeExternalOpen: () -> Unit = {},
    onTrainingResult: (TrainingItem, TrainingResultData, (LastTrainingImpact) -> Unit) -> Unit,
    onGameResult: (PracticalGameItem, TrainingResultData, (LastTrainingImpact) -> Unit) -> Unit = { _, _, _ -> }
) {
    val nciColors = NciThemeTokens.colors
    var activeTraining by remember(externalOpenTraining) { mutableStateOf(externalOpenTraining) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TrainingCategory?>(null) }
    var showAllAdultTrainings by remember { mutableStateOf(false) }
    var externalOpenGame by remember { mutableStateOf<PracticalGameItem?>(null) }

    val latestByTraining = remember(records) {
        records.groupBy { it.trainingId }.mapValues { (_, list) -> list.maxByOrNull { it.completedAt } }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (activeTraining == null && externalOpenGame == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrainingsSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeSubTab == tab,
                        onClick = { onSubTabChange(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("trainings_subtab_${tab.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.nciGoldContainer,
                            selectedLabelColor = nciColors.nciGold
                        )
                    )
                }
            }
        }

        AnimatedContent(targetState = activeTraining, label = "training_switch") { item ->
            if (item != null) {
                TrainingPlayerView(
                    training = item,
                    sound = sound,
                    lastRecord = latestByTraining[item.id],
                    onBack = {
                        activeTraining = null
                        onConsumeExternalOpen()
                    },
                    onOpenAnalysis = {
                        activeTraining = null
                        onConsumeExternalOpen()
                        onSubTabChange(TrainingsSubTab.ANALYSIS)
                    },
                    onSubmitResult = { result, onImpactReady ->
                        onTrainingResult(item, result, onImpactReady)
                    }
                )
            } else {
                when (activeSubTab) {
                    TrainingsSubTab.LIST -> TrainingListView(
                        activeAgeGroup = activeAgeGroup,
                        showAllAdult = showAllAdultTrainings,
                        onToggleShowAll = { showAllAdultTrainings = !showAllAdultTrainings },
                        bestByTraining = latestByTraining,
                        analysis = analysis,
                        currentStreak = currentStreak,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        selectedCategory = selectedCategory,
                        onCategoryChange = { selectedCategory = it },
                        onStartTraining = { activeTraining = it }
                    )
                    TrainingsSubTab.GAMES -> PracticalGamesSection(
                        activeAgeGroup = activeAgeGroup,
                        records = records,
                        sound = sound,
                        externalOpenGame = externalOpenGame,
                        onConsumeExternalGame = { externalOpenGame = null },
                        onOpenAnalysis = { onSubTabChange(TrainingsSubTab.ANALYSIS) },
                        onGameResult = onGameResult
                    )
                    TrainingsSubTab.ANALYSIS -> NciAnalysisDashboardView(
                        report = analysis,
                        programDays = programDays,
                        onStartTraining = { activeTraining = it },
                        onStartGame = { game ->
                            externalOpenGame = game
                            onSubTabChange(TrainingsSubTab.GAMES)
                        }
                    )
                    TrainingsSubTab.HISTORY -> TrainingHistoryView(records = records)
                }
            }
        }
    }
}

@Composable
private fun TrainingListView(
    activeAgeGroup: AgeGroup,
    showAllAdult: Boolean,
    onToggleShowAll: () -> Unit,
    bestByTraining: Map<Int, TrainingRecordEntity?>,
    analysis: NciAnalysisReport,
    currentStreak: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: TrainingCategory?,
    onCategoryChange: (TrainingCategory?) -> Unit,
    onStartTraining: (TrainingItem) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val all = remember(activeAgeGroup, showAllAdult) {
        if (showAllAdult || activeAgeGroup == AgeGroup.ADULTO) TrainingsRepository.all
        else AgeTrainingAdapter.trainingsFor(activeAgeGroup)
    }
    val filtered = remember(all, searchQuery, selectedCategory) {
        all.filter { item ->
            val catOk = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.shortDesc.lowercase().contains(q) ||
                item.code.lowercase().contains(q)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(
                    text = "${activeAgeGroup.label} — ${activeAgeGroup.phaseTitle}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${bestByTraining.keys.count { id -> all.any { it.id == id } }}/${all.size} praticados • Estado: ${analysis.overallState.label} (${analysis.overallState.scaleCode})",
                    style = MaterialTheme.typography.bodySmall,
                    color = stateColorFor(analysis.overallState)
                )
                if (activeAgeGroup != AgeGroup.ADULTO) {
                    Spacer(Modifier.height(6.dp))
                    FilterChip(
                        selected = showAllAdult,
                        onClick = onToggleShowAll,
                        label = {
                            Text(if (showAllAdult) "Mostrando todos os 39 (voltar p/ ${activeAgeGroup.label})" else "Ver também os 39 treinos completos")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.nciGoldContainer,
                            selectedLabelColor = nciColors.nciGold
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, nciColors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Marcos de Prática (10–20 min/dia)", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Motor + Emocional + Mental • Sequência atual: $currentStreak dia(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MilestoneTag("7d", currentStreak >= 7)
                            MilestoneTag("21d", currentStreak >= 21)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trainings_search_input"),
                placeholder = { Text("Buscar protocolo, jogo ou exercício...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategoryChange(null) },
                    label = { Text("Todos (${all.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = nciColors.nciGoldContainer,
                        selectedLabelColor = nciColors.nciGold
                    )
                )
                TrainingCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategoryChange(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.nciGoldContainer,
                            selectedLabelColor = nciColors.nciGold
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { training ->
            val lastRecord = bestByTraining[training.id]
            val fn = NciAnalyzer.functionForTraining(training.id)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onStartTraining(training) }
                    .testTag("training_card_${training.id}"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (lastRecord != null) nciColors.success.copy(alpha = 0.4f) else nciColors.borderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = nciColors.nciGoldContainer
                            ) {
                                Text(
                                    text = training.code,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = nciColors.nciGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${fn.shortLabel} • ${training.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = training.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = training.shortDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (lastRecord != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Último: ${lastRecord.metricLabel} (${lastRecord.score}/100)",
                                style = MaterialTheme.typography.labelSmall,
                                color = nciColors.success
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = if (lastRecord != null) Icons.Outlined.CheckCircle else Icons.Outlined.PlayArrow,
                        contentDescription = "Jogar",
                        tint = if (lastRecord != null) nciColors.success else nciColors.nciGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneTag(label: String, reached: Boolean) {
    val nciColors = NciThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (reached) nciColors.successContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, if (reached) nciColors.success else nciColors.borderSubtle)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (reached) nciColors.success else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun TrainingPlayerView(
    training: TrainingItem,
    sound: SoundManager,
    lastRecord: TrainingRecordEntity?,
    onBack: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onSubmitResult: (TrainingResultData, (LastTrainingImpact) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val nciColors = NciThemeTokens.colors
    var attemptNonce by remember(training.id) { mutableIntStateOf(0) }
    var impact by remember(training.id, attemptNonce) { mutableStateOf<LastTrainingImpact?>(null) }
    val fn = remember(training.id) { NciAnalyzer.functionForTraining(training.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("training_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                text = "${training.code} • Função: ${fn.label}",
                style = MaterialTheme.typography.labelMedium,
                color = nciColors.nciGold
            )
        }

        Column {
            Text(
                text = training.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = training.shortDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (lastRecord != null && impact == null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Último resultado: ${lastRecord.metricLabel} (${lastRecord.score}/100)",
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
            val callback: (TrainingResultData) -> Unit = { result ->
                onSubmitResult(result) { readyImpact -> impact = readyImpact }
            }
            when (training.engine) {
                TrainingEngine.COUNTDOWN_STEPS -> CountdownStepsEngine(training, sound, callback)
                TrainingEngine.BREATHING -> BreathingPacerEngine(sound, callback)
                TrainingEngine.BODY_CHECKLIST -> BodyChecklistEngine(training.checklistItems, sound, callback)
                TrainingEngine.SANDPILE_GAME -> SandpileStickGame(sound, callback)
                TrainingEngine.BALANCE_STEADY -> BalanceSteadyEngine(sound, callback)
                TrainingEngine.PRECISION_HOLD -> PrecisionHoldEngine(sound, callback)
                TrainingEngine.CALM_QUIZ_TIMER -> CalmQuizEngine(training.quizItems, sound, callback)
                TrainingEngine.REACTION_MS -> ReactionMsEngine(sound, callback)
                TrainingEngine.AB_CONFLICT -> AbConflictEngine(sound, callback)
                TrainingEngine.SOCIAL_TEST -> SocialTestEngine(training.socialScenarios, sound, callback)
                TrainingEngine.REWARD_DELAY -> RewardDelayEngine(sound, callback)
                TrainingEngine.SELF_TEST -> {
                    val opts = training.selfTestOptions ?: ("Corpo primeiro" to "Emoção primeiro")
                    SelfTestEngine(opts, training.selfTestExplanation, sound, callback)
                }
            }
        }
    }
}
