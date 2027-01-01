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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.content.TrainingsRepository
import com.example.data.db.TrainingRecordEntity
import com.example.data.model.TrainingCategory
import com.example.data.model.TrainingEngine
import com.example.data.model.TrainingItem
import com.example.ui.theme.NciThemeTokens

@Composable
fun TrainingsScreen(
    records: List<TrainingRecordEntity>,
    currentStreak: Int,
    sound: SoundManager,
    externalOpenTraining: TrainingItem? = null,
    onConsumeExternalOpen: () -> Unit = {},
    onTrainingCompleted: (TrainingItem, Int, String, Int?) -> Unit
) {
    var activeTraining by remember(externalOpenTraining) { mutableStateOf(externalOpenTraining) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TrainingCategory?>(null) }

    val bestByTraining = remember(records) {
        records.groupBy { it.trainingId }.mapValues { (_, list) -> list.maxByOrNull { it.completedAt } }
    }

    AnimatedContent(targetState = activeTraining, label = "training_switch") { item ->
        if (item != null) {
            TrainingPlayerView(
                training = item,
                sound = sound,
                lastMetric = bestByTraining[item.id]?.metricLabel,
                onBack = {
                    activeTraining = null
                    onConsumeExternalOpen()
                },
                onComplete = { score, metric, xpOverride ->
                    onTrainingCompleted(item, score, metric, xpOverride)
                }
            )
        } else {
            TrainingListView(
                bestByTraining = bestByTraining,
                currentStreak = currentStreak,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                selectedCategory = selectedCategory,
                onCategoryChange = { selectedCategory = it },
                onStartTraining = { activeTraining = it }
            )
        }
    }
}

@Composable
private fun TrainingListView(
    bestByTraining: Map<Int, TrainingRecordEntity?>,
    currentStreak: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: TrainingCategory?,
    onCategoryChange: (TrainingCategory?) -> Unit,
    onStartTraining: (TrainingItem) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val all = TrainingsRepository.all
    val filtered = remember(searchQuery, selectedCategory) {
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Treinos e Testes — 39 Jogáveis",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${bestByTraining.size} de ${all.size} praticados • Programa diário 10–20 min",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
                Spacer(Modifier.height(10.dp))
                // 7 & 21 days milestones pill card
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
                                text = "${training.durationLabel} • +${training.xpReward} XP",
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
                                text = "Último: ${lastRecord.metricLabel}",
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
    lastMetric: String?,
    onBack: () -> Unit,
    onComplete: (score: Int, metric: String, xpOverride: Int?) -> Unit
) {
    BackHandler(onBack = onBack)
    val nciColors = NciThemeTokens.colors
    var resultText by remember(training.id) { mutableStateOf<String?>(null) }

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
                text = "${training.code} • ${training.category.label}",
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
            if (lastMetric != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Último resultado salvo: $lastMetric",
                    style = MaterialTheme.typography.labelSmall,
                    color = nciColors.success
                )
            }
        }

        if (resultText != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = nciColors.successContainer,
                border = BorderStroke(1.dp, nciColors.success)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Resultado registrado offline", style = MaterialTheme.typography.titleMedium, color = nciColors.success)
                    Text(resultText ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text("Voltar para os 39 treinos", color = MaterialTheme.colorScheme.onPrimary)
            }
        } else {
            when (training.engine) {
                TrainingEngine.COUNTDOWN_STEPS -> CountdownStepsEngine(training, sound) { s, m ->
                    resultText = "$m (nota $s/100)"
                    onComplete(s, m, null)
                }
                TrainingEngine.BREATHING -> BreathingPacerEngine(sound) { s, m ->
                    resultText = "$m (nota $s/100)"
                    onComplete(s, m, null)
                }
                TrainingEngine.BODY_CHECKLIST -> BodyChecklistEngine(training.checklistItems, sound) { s, m ->
                    resultText = m
                    onComplete(s, m, null)
                }
                TrainingEngine.SANDPILE_GAME -> SandpileStickGame(sound) { s, m ->
                    resultText = m
                    onComplete(s, m, null)
                }
                TrainingEngine.BALANCE_STEADY -> BalanceSteadyEngine(sound) { s, m ->
                    resultText = "$m (nota $s/100)"
                    onComplete(s, m, null)
                }
                TrainingEngine.PRECISION_HOLD -> PrecisionHoldEngine(sound) { s, m ->
                    resultText = m
                    onComplete(s, m, null)
                }
                TrainingEngine.CALM_QUIZ_TIMER -> CalmQuizEngine(training.quizItems, sound) { s, m ->
                    resultText = "$m (nota $s/100)"
                    onComplete(s, m, null)
                }
                TrainingEngine.REACTION_MS -> ReactionMsEngine(sound) { s, m ->
                    resultText = "Tempo de reação: $m"
                    onComplete(s, m, null)
                }
                TrainingEngine.AB_CONFLICT -> AbConflictEngine(sound) { s, m ->
                    resultText = m
                    onComplete(s, m, null)
                }
                TrainingEngine.SOCIAL_TEST -> SocialTestEngine(training.socialScenarios, sound) { s, m ->
                    resultText = m
                    onComplete(s, m, null)
                }
                TrainingEngine.REWARD_DELAY -> RewardDelayEngine(sound) { s, m, xp ->
                    resultText = m
                    onComplete(s, m, xp)
                }
                TrainingEngine.SELF_TEST -> {
                    val opts = training.selfTestOptions ?: ("Corpo primeiro" to "Emoção primeiro")
                    SelfTestEngine(opts, training.selfTestExplanation, sound) { s, m ->
                        resultText = "Perfil anotado: $m"
                        onComplete(s, m, null)
                    }
                }
            }
        }
    }
}
