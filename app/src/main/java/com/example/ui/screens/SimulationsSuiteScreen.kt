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
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.content.SimulationsRepository
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.ProgramDayEntity
import com.example.data.db.ScaleAssessmentEntity
import com.example.data.db.SimulationRecordEntity
import com.example.data.model.SimulationChoice
import com.example.data.model.SimulationItem
import com.example.data.model.SimulationLayer
import com.example.ui.theme.NciThemeTokens

enum class PracticeSubTab(val label: String) {
    SIMULATIONS("18 Simulações"),
    PROGRAM_30("30 Dias"),
    SCALE("Escala NCI"),
    DIARY("Diário")
}

@Composable
fun SimulationsSuiteScreen(
    activeSubTab: PracticeSubTab,
    onSubTabChange: (PracticeSubTab) -> Unit,
    simulationRecords: List<SimulationRecordEntity>,
    programDays: Map<Int, ProgramDayEntity>,
    scaleAssessments: List<ScaleAssessmentEntity>,
    diaryEntries: List<DiaryEntryEntity>,
    onRecordSimulation: (Int, String, Int) -> Unit,
    onSaveProgramDay: (Int, String, Boolean, String, Boolean) -> Unit,
    onSaveScale: (Int, Int, Int, Int, Int) -> Unit,
    onAddDiary: (String, String, String, String, Boolean) -> Unit,
    onDeleteDiary: (Int) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var selectedSim by remember { mutableStateOf<SimulationItem?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (selectedSim == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PracticeSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeSubTab == tab,
                        onClick = { onSubTabChange(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("subtab_${tab.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = nciColors.nciGoldContainer,
                            selectedLabelColor = nciColors.nciGold
                        )
                    )
                }
            }
        }

        when (activeSubTab) {
            PracticeSubTab.SIMULATIONS -> {
                AnimatedContent(targetState = selectedSim, label = "sim_switch") { sim ->
                    if (sim != null) {
                        SimulationPlayerView(
                            sim = sim,
                            onBack = { selectedSim = null },
                            onPickChoice = { choice ->
                                onRecordSimulation(sim.id, choice.layer.name, choice.xp)
                            }
                        )
                    } else {
                        SimulationListView(
                            records = simulationRecords,
                            onSelect = { selectedSim = it }
                        )
                    }
                }
            }
            PracticeSubTab.PROGRAM_30 -> Program30DaysView(programDays, onSaveProgramDay)
            PracticeSubTab.SCALE -> ScaleAssessmentView(scaleAssessments, onSaveScale)
            PracticeSubTab.DIARY -> DiaryView(diaryEntries, onAddDiary, onDeleteDiary)
        }
    }
}

@Composable
private fun SimulationListView(
    records: List<SimulationRecordEntity>,
    onSelect: (SimulationItem) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val completedMap = remember(records) {
        records.groupBy { it.simulationId }.mapValues { (_, list) -> list.first().chosenLayer }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Simulações de Decisão", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "10 casos reais do manuscrito + 8 situações do dia a dia (${completedMap.size}/18 concluídas)",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }
        items(SimulationsRepository.all, key = { it.id }) { sim ->
            val lastLayer = completedMap[sim.id]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(sim) }
                    .testTag("simulation_card_${sim.id}"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (lastLayer != null) nciColors.success.copy(alpha = 0.4f) else nciColors.borderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sim.isManuscriptCore) nciColors.nciGoldContainer else nciColors.conscienteContainer
                            ) {
                                Text(
                                    text = if (sim.isManuscriptCore) "Caso #${sim.number}" else "Cotidiano #${sim.number}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sim.isManuscriptCore) nciColors.nciGold else nciColors.consciente,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (lastLayer != null) {
                                Text("Camada: $lastLayer", style = MaterialTheme.typography.labelSmall, color = nciColors.success)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(sim.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            sim.context,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (lastLayer != null) Icons.Outlined.CheckCircle else Icons.Outlined.PlayArrow,
                        contentDescription = "Simular",
                        tint = if (lastLayer != null) nciColors.success else nciColors.nciGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun SimulationPlayerView(
    sim: SimulationItem,
    onBack: () -> Unit,
    onPickChoice: (SimulationChoice) -> Unit
) {
    BackHandler(onBack = onBack)
    val nciColors = NciThemeTokens.colors
    var picked by remember(sim.id) { mutableStateOf<SimulationChoice?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                if (sim.isManuscriptCore) "Caso Real do Manuscrito #${sim.number}" else "Situação Cotidiana #${sim.number}",
                style = MaterialTheme.typography.labelMedium,
                color = nciColors.nciGold
            )
        }
        Text(sim.title, style = MaterialTheme.typography.headlineMedium)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, nciColors.borderSubtle)
        ) {
            Text(sim.context, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
        }
        Text("Qual decisão você tomaria agora?", style = MaterialTheme.typography.titleMedium)

        sim.choices.forEach { choice ->
            val accent = when (choice.layer) {
                SimulationLayer.IMPULSO -> nciColors.impulso
                SimulationLayer.NCI -> nciColors.nciGold
                SimulationLayer.CONSCIENTE -> nciColors.consciente
            }
            val isPicked = picked == choice
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = picked == null) {
                        picked = choice
                        onPickChoice(choice)
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (isPicked) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(if (isPicked) 1.5.dp else 1.dp, if (isPicked) accent else nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(choice.text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    if (picked != null) {
                        Text(
                            "Camada ${choice.layer.label} • +${choice.xp} XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        Text(choice.consequence, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (picked != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = nciColors.nciGoldContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Reflexão do método", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
                    Spacer(Modifier.height(4.dp))
                    Text(sim.reflection, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text("Voltar às 18 simulações", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
