package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.WorkRepository
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.ProgramDayEntity
import com.example.data.db.ScaleAssessmentEntity
import com.example.ui.theme.NciThemeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Program30DaysView(
    savedDays: Map<Int, ProgramDayEntity>,
    onSaveDay: (Int, String, Boolean, String, Boolean) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var editingDay by remember { mutableIntStateOf(0) }
    var situation by remember { mutableStateOf("") }
    var paused by remember { mutableStateOf(true) }
    var finalDecision by remember { mutableStateOf("") }
    var regret by remember { mutableStateOf(false) }

    val week1 = (1..7).mapNotNull { savedDays[it] }
    val week4 = (23..30).mapNotNull { savedDays[it] }
    val week1PausePct = if (week1.isEmpty()) 0 else (week1.count { it.paused } * 100) / week1.size
    val week4PausePct = if (week4.isEmpty()) 0 else (week4.count { it.paused } * 100) / week4.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Programa de 30 Dias", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Dias 1–7 pausa 3s • 8–15 respiração • 16–22 resistir ao prazer • 23–30 diálogos reais",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }
        // Week 1 vs Week 4 Comparison card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comparação Semana 1 × Semana 4", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Semana 1 (${week1.size}/7)", style = MaterialTheme.typography.labelSmall, color = nciColors.consciente)
                            LinearProgressIndicator(
                                progress = { week1PausePct / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                color = nciColors.consciente
                            )
                            Text("Pausou: $week1PausePct% • Arrep.: ${week1.count { it.regret }}", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Semana 4 (${week4.size}/8)", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
                            LinearProgressIndicator(
                                progress = { week4PausePct / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                                color = nciColors.nciGold
                            )
                            Text("Pausou: $week4PausePct% • Arrep.: ${week4.count { it.regret }}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (editingDay in 1..30) {
            val guide = WorkRepository.program30Days[editingDay - 1]
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, nciColors.nciGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ficha do Dia $editingDay — ${guide.phaseTitle}", style = MaterialTheme.typography.titleMedium, color = nciColors.nciGold)
                        Text(guide.challenge, style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = situation,
                            onValueChange = { situation = it },
                            label = { Text("Situação vivida") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Houve pausa antes de agir?")
                            Switch(checked = paused, onCheckedChange = { paused = it })
                        }
                        OutlinedTextField(
                            value = finalDecision,
                            onValueChange = { finalDecision = it },
                            label = { Text("Decisão final") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Houve arrependimento?")
                            Switch(checked = regret, onCheckedChange = { regret = it })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { editingDay = 0 },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) { Text("Cancelar") }
                            Button(
                                onClick = {
                                    onSaveDay(
                                        editingDay,
                                        situation.ifBlank { "Prática diária do dia $editingDay" },
                                        paused,
                                        finalDecision.ifBlank { if (paused) "Agi com calma" else "Reagi rápido" },
                                        regret
                                    )
                                    editingDay = 0
                                },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("save_program_day_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                            ) { Text("Salvar ficha", color = MaterialTheme.colorScheme.onPrimary) }
                        }
                    }
                }
            }
        }

        items(WorkRepository.program30Days, key = { it.day }) { guide ->
            val saved = savedDays[guide.day]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        editingDay = guide.day
                        situation = saved?.situation ?: ""
                        paused = saved?.paused ?: true
                        finalDecision = saved?.finalDecision ?: ""
                        regret = saved?.regret ?: false
                    },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (saved != null) nciColors.success.copy(alpha = 0.4f) else nciColors.borderSubtle)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dia ${guide.day} • ${guide.phaseTitle}", style = MaterialTheme.typography.labelSmall, color = nciColors.nciGold)
                        Text(guide.challenge, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        if (saved != null) {
                            Text(
                                "Salvo: ${if (saved.paused) "Com pausa" else "Sem pausa"} • ${saved.finalDecision}",
                                style = MaterialTheme.typography.labelSmall,
                                color = nciColors.success
                            )
                        }
                    }
                    if (saved != null) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = "Feito", tint = nciColors.success, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun ScaleAssessmentView(
    history: List<ScaleAssessmentEntity>,
    onSave: (Int, Int, Int, Int, Int) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val answers = remember { mutableStateMapOf<Int, Int>() }
    val questions = WorkRepository.scaleQuestions
    val allAnswered = answers.size == questions.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Escala NCI-0 a NCI-5", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Autodiagnóstico medindo Velocidade, Precisão e Controle (salvo localmente).",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }
        history.firstOrNull()?.let { latest ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = nciColors.nciGoldContainer,
                    border = BorderStroke(1.dp, nciColors.nciGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Último resultado: NCI-${latest.level}", style = MaterialTheme.typography.titleLarge, color = nciColors.nciGold)
                        Text(
                            "Velocidade: ${latest.speedScore}/10 • Precisão: ${latest.precisionScore}/10 • Controle: ${latest.controlScore}/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        items(questions, key = { it.id }) { q ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.dimension.uppercase(), style = MaterialTheme.typography.labelSmall, color = nciColors.consciente)
                    Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                    q.options.forEach { (label, score) ->
                        val picked = answers[q.id] == score
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { answers[q.id] = score },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) nciColors.nciGoldContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, if (picked) nciColors.nciGold else nciColors.borderSubtle)
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(11.dp))
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = {
                    val speed = (answers[1] ?: 0) + (answers[2] ?: 0)
                    val prec = (answers[3] ?: 0) + (answers[4] ?: 0)
                    val ctrl = (answers[5] ?: 0) + (answers[6] ?: 0)
                    val total = speed + prec + ctrl // 0..30
                    val level = ((total / 6.0).toInt()).coerceIn(0, 5)
                    onSave(level, speed, prec, ctrl, total)
                    answers.clear()
                },
                enabled = allAnswered,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_scale_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
            ) {
                Text(
                    if (allAnswered) "Calcular e salvar nível NCI" else "Responda todas (${answers.size}/${questions.size})",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun DiaryView(
    entries: List<DiaryEntryEntity>,
    onAdd: (String, String, String, String, Boolean) -> Unit,
    onDelete: (Int) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    var situation by remember { mutableStateOf("") }
    var bodySignal by remember { mutableStateOf("Aperto no peito") }
    var actionTaken by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("") }
    var brakeAppeared by remember { mutableStateOf(true) }

    val signalSuggestions = listOf("Aperto no peito", "Maxilar travado", "Vontade de silêncio", "Respiração curta", "Calor no rosto")
    val signalCounts = remember(entries) {
        entries.groupingBy { it.bodySignal }.eachCount().entries.sortedByDescending { it.value }
    }
    val sdf = remember { SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Diário do NCI", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Registre quando o freio interno apareceu, o sinal do corpo e o que ocorreu depois.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Novo registro", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = situation,
                        onValueChange = { situation = it },
                        label = { Text("Situação") },
                        modifier = Modifier.fillMaxWidth().testTag("diary_situation_input"),
                        singleLine = true
                    )
                    Text("Sinal do corpo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        signalSuggestions.take(3).forEach { s ->
                            FilterChip(
                                selected = bodySignal == s,
                                onClick = { bodySignal = s },
                                label = { Text(s.substringBefore(" "), maxLines = 1) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = bodySignal,
                        onValueChange = { bodySignal = it },
                        label = { Text("Detalhe do sinal físico") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = actionTaken,
                        onValueChange = { actionTaken = it },
                        label = { Text("O que você fez") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = outcome,
                        onValueChange = { outcome = it },
                        label = { Text("O que aconteceu depois") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("O freio interno apareceu?")
                        Switch(checked = brakeAppeared, onCheckedChange = { brakeAppeared = it })
                    }
                    Button(
                        onClick = {
                            if (situation.isNotBlank()) {
                                onAdd(
                                    situation.trim(),
                                    bodySignal.trim().ifEmpty { "Não especificado" },
                                    actionTaken.trim().ifEmpty { "Pausei e observei" },
                                    outcome.trim().ifEmpty { "Maior clareza" },
                                    brakeAppeared
                                )
                                situation = ""
                                actionTaken = ""
                                outcome = ""
                            }
                        },
                        enabled = situation.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("diary_save_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                    ) {
                        Text("Salvar no Diário (+20 XP)", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
        if (signalCounts.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = nciColors.conscienteContainer.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PADRÃO DE SINAIS AO LONGO DO TEMPO", style = MaterialTheme.typography.labelSmall, color = nciColors.consciente)
                        signalCounts.take(4).forEach { (sig, count) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sig, style = MaterialTheme.typography.bodySmall)
                                Text("${count}x", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = nciColors.nciGold)
                            }
                        }
                    }
                }
            }
        }
        items(entries, key = { it.id }) { entry ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (entry.brakeAppeared) nciColors.success.copy(alpha = 0.35f) else nciColors.borderSubtle)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "${sdf.format(Date(entry.createdAt))} • ${if (entry.brakeAppeared) "Freio apareceu" else "Impulso venceu"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.brakeAppeared) nciColors.success else nciColors.impulso
                        )
                        Text(entry.situation, style = MaterialTheme.typography.titleMedium)
                        Text("Sinal: ${entry.bodySignal}", style = MaterialTheme.typography.bodySmall, color = nciColors.nciGold)
                        Text("Ação: ${entry.actionTaken}", style = MaterialTheme.typography.bodySmall)
                        Text("Depois: ${entry.outcome}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(entry.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Apagar registro", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}
