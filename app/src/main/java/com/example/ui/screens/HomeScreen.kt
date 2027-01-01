package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.WorkRepository
import com.example.data.model.TrainingItem
import com.example.ui.NciUiState
import com.example.ui.components.AuthorAttributionBanner
import com.example.ui.components.LivingThreeLayersDiagram
import com.example.ui.components.SectionMetricPill
import com.example.ui.components.SevenDayEvolutionChart
import com.example.ui.theme.NciThemeTokens

@Composable
fun HomeScreen(
    state: NciUiState,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onStartDailyPractice: (TrainingItem) -> Unit,
    onOpenLessons: () -> Unit,
    onOpenProgram30: () -> Unit,
    onOpenScale: () -> Unit,
    onOpenDiary: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGames: () -> Unit = {},
    onOpenAgeSettings: () -> Unit = {},
    onLayerTapSound: () -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val xpFraction by animateFloatAsState(
        targetValue = state.xpProgressFraction,
        animationSpec = tween(700),
        label = "xp_bar"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        nciColors.nciGold.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with title, author, offline badge & theme/sound toggles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = nciColors.successContainer
                        ) {
                            Text(
                                text = "Gratuito • Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = nciColors.success,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onOpenAgeSettings)
                                .testTag("home_age_chip"),
                            shape = RoundedCornerShape(999.dp),
                            color = nciColors.nciGoldContainer
                        ) {
                            Text(
                                text = "${state.activeAgeGroup.label}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = nciColors.nciGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Núcleo de Consciência Interna",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "NCI • Autor: ${WorkRepository.AUTHOR_FULL_NAME}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = nciColors.nciGold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (state.profile.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                            contentDescription = if (state.profile.soundEnabled) "Desativar sons" else "Ativar sons",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("toggle_theme_button")
                    ) {
                        Icon(
                            imageVector = if (state.profile.darkThemeEnabled) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Alternar tema",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Level & XP Strength Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(nciColors.nciGoldGlow, nciColors.nciGold)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${state.level}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Nível ${state.level} • ${state.levelTitle}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${state.profile.totalXp} XP total • ${200 - state.xpInCurrentLevel} XP p/ próximo nível",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = nciColors.impulsoContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = "Sequência de dias",
                                    tint = nciColors.impulso,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.profile.currentStreak}d",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = nciColors.impulso
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { xpFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = nciColors.nciGold,
                        trackColor = nciColors.borderSubtle.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionMetricPill(
                            label = "Lições",
                            value = "${state.completedLessonIds.size}/${state.totalLessons}",
                            color = nciColors.consciente,
                            modifier = Modifier.weight(1f)
                        )
                        SectionMetricPill(
                            label = "Treinos",
                            value = "${state.completedTrainingsCount}/${state.totalTrainings}",
                            color = nciColors.nciGold,
                            modifier = Modifier.weight(1f)
                        )
                        SectionMetricPill(
                            label = "Simul.",
                            value = "${state.completedSimulationsCount}/${state.totalSimulations}",
                            color = nciColors.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Estado Real do NCI (baseado no desempenho real dos treinos, NÃO em XP)
        item {
            val report = state.analysis
            val stateAccent = stateColorFor(report.overallState)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_nci_state_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, stateAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ESTADO REAL DO NCI • ${report.overallState.scaleCode}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = stateAccent
                            )
                            Text(
                                text = if (report.totalAttempts == 0) {
                                    "Sem treinos avaliados ainda"
                                } else {
                                    "${report.overallState.label} (${report.overallScore}/100)"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = stateAccent
                            )
                        }
                        if (report.possibleFatigue) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = nciColors.impulsoContainer
                            ) {
                                Text(
                                    text = "Possível fadiga",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = nciColors.impulso,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    FiveLevelScaleBar(currentState = report.overallState)
                    Text(
                        text = "Definido pelo desempenho real nos treinos registrados (nunca só por XP).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenAnalysis,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_open_analysis_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = nciColors.nciGold)
                        ) {
                            Text("Ver análise", color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Button(
                            onClick = onOpenHistory,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_open_history_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("Histórico (${state.trainingRecords.size})")
                        }
                    }
                    Button(
                        onClick = onOpenGames,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_open_games_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = nciColors.conscienteContainer,
                            contentColor = nciColors.consciente
                        )
                    ) {
                        Text("Jogos práticos — ${state.activeAgeGroup.label} (${state.completedGamesCount} jogados)")
                    }
                }
            }
        }

        // Living 3-Layer Diagram
        item {
            LivingThreeLayersDiagram(onLayerSelected = { onLayerTapSound() })
        }

        // Daily Practice Card
        item {
            val daily = state.dailyPractice
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_practice_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (state.isDailyPracticeDoneToday) nciColors.success.copy(alpha = 0.45f)
                    else nciColors.nciGold.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRÁTICA DO DIA",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isDailyPracticeDoneToday) nciColors.success else nciColors.nciGold
                        )
                        if (state.isDailyPracticeDoneToday) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Concluída",
                                    tint = nciColors.success,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Concluída hoje",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nciColors.success
                                )
                            }
                        } else {
                            Text(
                                text = "${daily.durationLabel} • +${daily.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = daily.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = daily.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onStartDailyPractice(daily) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_daily_practice_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = nciColors.nciGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.isDailyPracticeDoneToday) "Praticar novamente" else "Iniciar prática agora",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 7-day Evolution Chart
        item {
            SevenDayEvolutionChart(bars = state.sevenDayChart)
        }

        // Quick access row: 30-day program, Scale, Diary
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ferramentas de Acompanhamento",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolCard(
                        title = "30 Dias",
                        subtitle = "${state.programDays.size}/30 dias",
                        icon = Icons.Outlined.CalendarMonth,
                        accent = nciColors.nciGold,
                        onClick = onOpenProgram30,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_program_30")
                    )
                    QuickToolCard(
                        title = "Escala",
                        subtitle = state.latestScaleLevel?.let { "NCI-$it" } ?: "Avaliar",
                        icon = Icons.Outlined.Assessment,
                        accent = nciColors.consciente,
                        onClick = onOpenScale,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_scale")
                    )
                    QuickToolCard(
                        title = "Diário",
                        subtitle = "${state.diaryEntries.size} reg.",
                        icon = Icons.Outlined.EditNote,
                        accent = nciColors.success,
                        onClick = onOpenDiary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_diary")
                    )
                }
            }
        }

        // Shortcut to 56 lessons
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenLessons)
                    .testTag("home_lessons_shortcut"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, nciColors.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Continuar as 56 lições do manuscrito",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Abertura, Capítulos 1–40, 8 Áreas da Vida, Cérebro e 5 Blocos Finais",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Ir para lições",
                        tint = nciColors.nciGold
                    )
                }
            }
        }

        // Author & Disclaimer Footer
        item {
            AuthorAttributionBanner()
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1
            )
        }
    }
}
