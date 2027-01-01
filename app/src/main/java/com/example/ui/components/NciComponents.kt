package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.WorkRepository
import com.example.ui.DayBarData
import com.example.ui.theme.NciThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AuthorAttributionBanner(modifier: Modifier = Modifier) {
    val nciColors = NciThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = nciColors.nciGoldContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = "Autoria",
                tint = nciColors.nciGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Teoria e método de ${WorkRepository.AUTHOR_FULL_NAME} • Não é ciência comprovada nem tratamento médico",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun LivingThreeLayersDiagram(
    onLayerSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val nciColors = NciThemeTokens.colors
    var selectedLayer by remember { mutableIntStateOf(1) } // 0 = Impulso, 1 = NCI, 2 = Consciente

    val infiniteTransition = rememberInfiniteTransition(label = "nci_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = { it }),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val layerDescriptions = listOf(
        "Subconsciente Impulsivo: rápido e automático. Dispara raiva, medo, pressa ou desejo imediato antes de você pensar.",
        "Núcleo de Consciência Interna (NCI): a terceira camada em dourado. É o freio silencioso, alerta pré-lógico e modulador que segura a explosão e libera coragem.",
        "Consciente Racional: analítico e calmo. Planeja, argumenta e escolhe com clareza depois que o NCI abre espaço."
    )
    val layerTitles = listOf("1. Impulso", "2. NCI — Freio Dourado", "3. Consciente")
    val layerAccent by animateColorAsState(
        targetValue = when (selectedLayer) {
            0 -> nciColors.impulso
            1 -> nciColors.nciGold
            else -> nciColors.consciente
        },
        label = "accent"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, nciColors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DIAGRAMA VIVO DAS TRÊS CAMADAS",
                style = MaterialTheme.typography.labelSmall,
                color = nciColors.nciGold
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .semantics { contentDescription = "Diagrama interativo das três camadas cognitivas" },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(204.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.minDimension * 0.46f

                    // Ambient gold glow behind middle layer
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                nciColors.nciGold.copy(alpha = 0.22f + pulse * 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxR * 0.92f
                        ),
                        radius = maxR * 0.92f,
                        center = Offset(cx, cy)
                    )

                    // Layer 1: Impulso (outer terracotta ring)
                    val outerStroke = if (selectedLayer == 0) 9.dp.toPx() else 5.dp.toPx()
                    drawCircle(
                        color = nciColors.impulso.copy(alpha = if (selectedLayer == 0) 0.95f else 0.55f),
                        radius = maxR,
                        center = Offset(cx, cy),
                        style = Stroke(width = outerStroke)
                    )

                    // Layer 2: NCI (middle glowing gold ring with sweeping arc)
                    val midR = maxR * 0.70f
                    val midStroke = if (selectedLayer == 1) 11.dp.toPx() else 7.dp.toPx()
                    drawCircle(
                        color = nciColors.nciGold.copy(alpha = 0.28f),
                        radius = midR,
                        center = Offset(cx, cy),
                        style = Stroke(width = midStroke)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                nciColors.nciGold,
                                nciColors.nciGoldGlow,
                                nciColors.nciGold
                            ),
                            center = Offset(cx, cy)
                        ),
                        startAngle = orbitAngle,
                        sweepAngle = 250f + pulse * 30f,
                        useCenter = false,
                        topLeft = Offset(cx - midR, cy - midR),
                        size = Size(midR * 2f, midR * 2f),
                        style = Stroke(width = midStroke, cap = StrokeCap.Round)
                    )

                    // Orbiting luminous point on NCI ring
                    val rad = (orbitAngle + 250f) * PI / 180.0
                    val px = cx + (midR * cos(rad)).toFloat()
                    val py = cy + (midR * sin(rad)).toFloat()
                    drawCircle(
                        color = nciColors.nciGoldGlow,
                        radius = 5.dp.toPx() + pulse * 2.dp.toPx(),
                        center = Offset(px, py)
                    )

                    // Layer 3: Consciente (inner serene blue ring)
                    val innerR = maxR * 0.40f
                    val innerStroke = if (selectedLayer == 2) 9.dp.toPx() else 5.dp.toPx()
                    drawCircle(
                        color = nciColors.consciente.copy(alpha = if (selectedLayer == 2) 0.95f else 0.65f),
                        radius = innerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = innerStroke)
                    )

                    // Core dot
                    drawCircle(
                        color = nciColors.nciGoldGlow.copy(alpha = 0.55f + pulse * 0.3f),
                        radius = innerR * 0.26f,
                        center = Offset(cx, cy)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NCI",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = nciColors.nciGoldGlow
                    )
                }
            }

            // Interactive layer selector chips (48dp touch height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Impulso" to nciColors.impulso, "NCI" to nciColors.nciGold, "Consciente" to nciColors.consciente)
                    .forEachIndexed { idx, (label, color) ->
                        val active = selectedLayer == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedLayer = idx
                                    onLayerSelected(idx)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) color.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) color else nciColors.borderSubtle
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
            }

            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(layerAccent.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = layerTitles[selectedLayer],
                    style = MaterialTheme.typography.labelLarge,
                    color = layerAccent
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = layerDescriptions[selectedLayer],
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun SevenDayEvolutionChart(
    bars: List<DayBarData>,
    modifier: Modifier = Modifier
) {
    val nciColors = NciThemeTokens.colors
    val maxXp = (bars.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(60)
    val total7Days = bars.sumOf { it.xp }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, nciColors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Evolução dos 7 Dias",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Progresso salvo somente neste celular",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = nciColors.nciGoldContainer
                ) {
                    Text(
                        text = "+$total7Days XP",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = nciColors.nciGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { bar ->
                    val targetFraction = (bar.xp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f)
                    val animatedFrac by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(600),
                        label = "bar_${bar.dateKey}"
                    )
                    val isToday = bar.shortLabel == "Hoje"
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (bar.xp > 0) {
                            Text(
                                text = "${bar.xp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) nciColors.nciGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                        ) {
                            val barWidth = size.width * 0.64f
                            val xOffset = (size.width - barWidth) / 2f
                            // Track
                            drawRoundRect(
                                color = nciColors.borderSubtle.copy(alpha = 0.45f),
                                topLeft = Offset(xOffset, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                            // Filled bar
                            val filledH = (size.height * animatedFrac).coerceAtLeast(
                                if (bar.xp > 0) 6.dp.toPx() else 0f
                            )
                            if (filledH > 0f) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = if (isToday) {
                                            listOf(nciColors.nciGoldGlow, nciColors.nciGold)
                                        } else {
                                            listOf(nciColors.nciGold.copy(alpha = 0.85f), nciColors.consciente.copy(alpha = 0.7f))
                                        }
                                    ),
                                    topLeft = Offset(xOffset, size.height - filledH),
                                    size = Size(barWidth, filledH),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = bar.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isToday) nciColors.nciGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionMetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
