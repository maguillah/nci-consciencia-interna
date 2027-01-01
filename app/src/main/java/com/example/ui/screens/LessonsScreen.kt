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
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.content.LessonsRepository
import com.example.data.content.WorkRepository
import com.example.data.model.Lesson
import com.example.data.model.LessonCategory
import com.example.ui.components.AuthorAttributionBanner
import com.example.ui.theme.NciThemeTokens

@Composable
fun LessonsScreen(
    completedIds: Set<Int>,
    onToggleComplete: (Int) -> Unit
) {
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<LessonCategory?>(null) }

    AnimatedContent(targetState = selectedLesson, label = "lesson_transition") { lesson ->
        if (lesson != null) {
            LessonDetailView(
                lesson = lesson,
                isCompleted = completedIds.contains(lesson.id),
                onBack = { selectedLesson = null },
                onToggleComplete = { onToggleComplete(lesson.id) },
                onNext = {
                    val idx = LessonsRepository.all.indexOfFirst { it.id == lesson.id }
                    if (idx in 0 until LessonsRepository.all.lastIndex) {
                        selectedLesson = LessonsRepository.all[idx + 1]
                    } else {
                        selectedLesson = null
                    }
                }
            )
        } else {
            LessonListView(
                completedIds = completedIds,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                selectedCategory = selectedCategory,
                onCategoryChange = { selectedCategory = it },
                onSelectLesson = { selectedLesson = it }
            )
        }
    }
}

@Composable
private fun LessonListView(
    completedIds: Set<Int>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: LessonCategory?,
    onCategoryChange: (LessonCategory?) -> Unit,
    onSelectLesson: (Lesson) -> Unit
) {
    val nciColors = NciThemeTokens.colors
    val allLessons = LessonsRepository.all
    val filtered = remember(searchQuery, selectedCategory) {
        allLessons.filter { lesson ->
            val matchesCat = selectedCategory == null || lesson.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                lesson.title.lowercase().contains(q) ||
                lesson.subtitle.lowercase().contains(q) ||
                lesson.code.lowercase().contains(q) ||
                lesson.summary.lowercase().contains(q) ||
                lesson.bodyParagraphs.any { it.lowercase().contains(q) }
            matchesCat && matchesQuery
        }
    }
    val progress = if (allLessons.isEmpty()) 0f else completedIds.size.toFloat() / allLessons.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Teoria Completa — 56 Lições",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Núcleo de Consciência Interna • Autor: ${WorkRepository.AUTHOR_FULL_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = nciColors.nciGold
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${completedIds.size} de ${allLessons.size} concluídas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = nciColors.nciGold
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = nciColors.nciGold,
                    trackColor = nciColors.borderSubtle.copy(alpha = 0.6f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lessons_search_input"),
                placeholder = { Text("Buscar tema, capítulo ou palavra-chave...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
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
                    label = { Text("Todas (${allLessons.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = nciColors.nciGoldContainer,
                        selectedLabelColor = nciColors.nciGold
                    )
                )
                LessonCategory.entries.forEach { cat ->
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

        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = "Nenhuma lição encontrada para \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { lesson ->
                val done = completedIds.contains(lesson.id)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectLesson(lesson) }
                        .testTag("lesson_card_${lesson.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (done) nciColors.success.copy(alpha = 0.4f) else nciColors.borderSubtle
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
                                    color = if (done) nciColors.successContainer else nciColors.nciGoldContainer
                                ) {
                                    Text(
                                        text = lesson.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done) nciColors.success else nciColors.nciGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${lesson.readMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lesson.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (done) "Concluída" else "Pendente",
                            tint = if (done) nciColors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: Lesson,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onNext: () -> Unit
) {
    BackHandler(onBack = onBack)
    val nciColors = NciThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("lesson_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                text = "${lesson.code} • ${lesson.category.label}",
                style = MaterialTheme.typography.labelMedium,
                color = nciColors.nciGold
            )
        }

        Column {
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = lesson.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Autoria: ${WorkRepository.AUTHOR_FULL_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = nciColors.nciGold
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = nciColors.nciGoldContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, nciColors.nciGold.copy(alpha = 0.35f))
        ) {
            Text(
                text = lesson.summary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(14.dp)
            )
        }

        lesson.bodyParagraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, nciColors.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PONTOS-CHAVE DO MANUSCRITO",
                    style = MaterialTheme.typography.labelSmall,
                    color = nciColors.consciente
                )
                lesson.keyPoints.forEach { point ->
                    Text(
                        text = "• $point",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onToggleComplete,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("lesson_complete_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) nciColors.success else nciColors.nciGold,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isCompleted) "Concluída ✓" else "Concluir (+25 XP)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Button(
                onClick = onNext,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("lesson_next_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("Próxima")
            }
        }

        AuthorAttributionBanner()
        Spacer(Modifier.height(12.dp))
    }
}
