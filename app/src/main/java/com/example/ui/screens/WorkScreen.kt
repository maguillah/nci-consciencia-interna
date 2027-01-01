package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.data.content.WorkRepository
import com.example.data.model.AgeGroup
import com.example.ui.theme.NciThemeTokens

@Composable
fun WorkScreen(
    darkThemeEnabled: Boolean,
    soundEnabled: Boolean,
    activeAgeGroup: AgeGroup = AgeGroup.ADULTO,
    onChangeAgeGroup: (AgeGroup) -> Unit = {},
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("A Obra e Registro da Teoria", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${WorkRepository.THEORY_FULL_NAME} (NCI)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = nciColors.nciGold
                )
            }
        }

        // Registro da teoria
        item {
            WorkSectionCard(title = "Registro da Teoria", accent = nciColors.nciGold) {
                Text("Nome exato da teoria: ${WorkRepository.THEORY_FULL_NAME}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                Text("Abreviação: NCI", style = MaterialTheme.typography.bodyMedium)
                Text("Autoria exclusiva: ${WorkRepository.AUTHOR_FULL_NAME}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = nciColors.nciGold)
                Text(
                    "Status: teoria e método autoral em formato educativo e aberto à avaliação científica independente. Não constitui ciência comprovada nem tratamento médico. Nenhum dado pessoal de contato ou documento é exposto neste registro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hipóteses H1 a H5
        item {
            WorkSectionCard(title = "Hipóteses Testáveis (H1 a H5)", accent = nciColors.consciente) {
                WorkRepository.hypotheses.forEach { h ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, nciColors.borderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${h.code} — ${h.title}", style = MaterialTheme.typography.labelLarge, color = nciColors.nciGold)
                            Text(h.statement, style = MaterialTheme.typography.bodySmall)
                            Text("Medida: ${h.observableMeasure}", style = MaterialTheme.typography.labelSmall, color = nciColors.consciente)
                        }
                    }
                }
            }
        }

        // Resumo Científico
        item {
            WorkSectionCard(title = "Resumo do Artigo Científico", accent = nciColors.nciGold) {
                Text(WorkRepository.SCIENTIFIC_SUMMARY, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Protocolo Experimental
        item {
            WorkSectionCard(title = "Protocolo Experimental", accent = nciColors.success) {
                Text(WorkRepository.EXPERIMENTAL_PROTOCOL, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Resumo Técnico
        item {
            WorkSectionCard(title = "Resumo Técnico", accent = nciColors.consciente) {
                Text(WorkRepository.TECHNICAL_SUMMARY, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Divergências Internas do Manuscrito
        item {
            WorkSectionCard(title = "Divergências Internas do Manuscrito", accent = nciColors.impulso) {
                Text(
                    "Registradas com honestidade intelectual para transparência editorial e acadêmica:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WorkRepository.divergences.forEach { d ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = nciColors.impulsoContainer.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(d.topic, style = MaterialTheme.typography.labelLarge, color = nciColors.impulso)
                            Text(d.detail, style = MaterialTheme.typography.bodySmall)
                            Text(d.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Modelo de e-mail para universidades copiável
        item {
            WorkSectionCard(title = "Modelo de E-mail para Universidades", accent = nciColors.nciGold) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, nciColors.borderSubtle)
                ) {
                    Text(
                        WorkRepository.UNIVERSITY_EMAIL_TEMPLATE,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(WorkRepository.UNIVERSITY_EMAIL_TEMPLATE))
                        onCopiedMessage("Modelo de e-mail copiado com sucesso!")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("copy_university_email_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copiar modelo de e-mail", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        // Preferências Locais (Offline)
        item {
            WorkSectionCard(title = "Preferências do Aplicativo", accent = nciColors.consciente) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (darkThemeEnabled) Icons.Outlined.DarkMode else Icons.Outlined.LightMode, contentDescription = null)
                        Text("Tema escuro (Obsidiana e Ouro)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = darkThemeEnabled, onCheckedChange = { onToggleTheme() })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff, contentDescription = null)
                        Text("Sons suaves offline", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = soundEnabled, onCheckedChange = { onToggleSound() })
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Faixa etária dos treinos e jogos",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${activeAgeGroup.label}: ${activeAgeGroup.phaseTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AgeGroup.entries.forEach { group ->
                        FilterChip(
                            selected = activeAgeGroup == group,
                            onClick = { onChangeAgeGroup(group) },
                            label = { Text(group.label) },
                            modifier = Modifier.testTag("settings_age_${group.key.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = nciColors.nciGoldContainer,
                                selectedLabelColor = nciColors.nciGold
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun WorkSectionCard(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    val nciColors = NciThemeTokens.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, nciColors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
            content()
        }
    }
}
