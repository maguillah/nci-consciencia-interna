package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.TrainingItem
import com.example.ui.NciViewModel
import com.example.ui.screens.AgeOnboardingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.PracticeSubTab
import com.example.ui.screens.SimulationsSuiteScreen
import com.example.ui.screens.TrainingsScreen
import com.example.ui.screens.TrainingsSubTab
import com.example.ui.screens.WorkScreen
import com.example.ui.theme.NciTheme
import com.example.ui.theme.NciThemeTokens
import kotlinx.coroutines.flow.collectLatest

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Início", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    LESSONS("Teoria", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_lessons"),
    TRAININGS("Treinos", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_trainings"),
    SIMULATE("Simular", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_simulate"),
    WORK("A Obra", Icons.Filled.Book, Icons.Outlined.Book, "nav_work")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: NciViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            NciTheme(darkTheme = state.profile.darkThemeEnabled) {
                NciAppRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun NciAppRoot(vm: NciViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val nciColors = NciThemeTokens.colors
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeSubTab by remember { mutableStateOf(PracticeSubTab.SIMULATIONS) }
    var trainingsSubTab by remember { mutableStateOf(TrainingsSubTab.LIST) }
    var externalOpenTraining by remember { mutableStateOf<TrainingItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    if (!state.profile.ageGroupSelected) {
        AgeOnboardingScreen(
            initialGroup = state.activeAgeGroup,
            onConfirmAgeGroup = { group -> vm.setAgeGroup(group) }
        )
        return
    }

    LaunchedEffect(Unit) {
        vm.toastEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (currentTab != MainTab.HOME) {
        BackHandler { currentTab = MainTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    vm.sound.playTap()
                                    currentTab = tab
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = nciColors.nciGold,
                                    selectedTextColor = nciColors.nciGold,
                                    indicatorColor = nciColors.nciGoldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    vm.sound.playTap()
                                    currentTab = tab
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = nciColors.nciGold,
                                    selectedTextColor = nciColors.nciGold,
                                    indicatorColor = nciColors.nciGoldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        Crossfade(targetState = currentTab, label = "main_tab") { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    state = state,
                                    onToggleTheme = { vm.toggleTheme() },
                                    onToggleSound = { vm.toggleSound() },
                                    onStartDailyPractice = { training ->
                                        vm.sound.playTap()
                                        externalOpenTraining = training
                                        currentTab = MainTab.TRAININGS
                                    },
                                    onOpenLessons = { currentTab = MainTab.LESSONS },
                                    onOpenProgram30 = {
                                        activeSubTab = PracticeSubTab.PROGRAM_30
                                        currentTab = MainTab.SIMULATE
                                    },
                                    onOpenScale = {
                                        activeSubTab = PracticeSubTab.SCALE
                                        currentTab = MainTab.SIMULATE
                                    },
                                    onOpenDiary = {
                                        activeSubTab = PracticeSubTab.DIARY
                                        currentTab = MainTab.SIMULATE
                                    },
                                    onOpenAnalysis = {
                                        trainingsSubTab = TrainingsSubTab.ANALYSIS
                                        currentTab = MainTab.TRAININGS
                                    },
                                    onOpenHistory = {
                                        trainingsSubTab = TrainingsSubTab.HISTORY
                                        currentTab = MainTab.TRAININGS
                                    },
                                    onOpenGames = {
                                        trainingsSubTab = TrainingsSubTab.GAMES
                                        currentTab = MainTab.TRAININGS
                                    },
                                    onOpenAgeSettings = {
                                        currentTab = MainTab.WORK
                                    },
                                    onLayerTapSound = { vm.sound.playTap() }
                                )

                                MainTab.LESSONS -> LessonsScreen(
                                    completedIds = state.completedLessonIds,
                                    onToggleComplete = { vm.toggleLessonComplete(it) }
                                )

                                MainTab.TRAININGS -> TrainingsScreen(
                                    activeAgeGroup = state.activeAgeGroup,
                                    records = state.trainingRecords,
                                    analysis = state.analysis,
                                    programDays = state.programDays,
                                    currentStreak = state.profile.currentStreak,
                                    sound = vm.sound,
                                    activeSubTab = trainingsSubTab,
                                    onSubTabChange = { trainingsSubTab = it },
                                    externalOpenTraining = externalOpenTraining,
                                    onConsumeExternalOpen = { externalOpenTraining = null },
                                    onTrainingResult = { training, result, onImpactReady ->
                                        vm.recordTrainingResult(training, result, onImpactReady)
                                    },
                                    onGameResult = { game, result, onImpactReady ->
                                        vm.recordGameResult(game, result, onImpactReady)
                                    }
                                )

                                MainTab.SIMULATE -> SimulationsSuiteScreen(
                                    activeSubTab = activeSubTab,
                                    onSubTabChange = { activeSubTab = it },
                                    simulationRecords = state.simulationRecords,
                                    programDays = state.programDays,
                                    scaleAssessments = state.scaleAssessments,
                                    diaryEntries = state.diaryEntries,
                                    onRecordSimulation = { id, layer, xp ->
                                        vm.recordSimulation(id, layer, xp)
                                    },
                                    onSaveProgramDay = { day, sit, paused, dec, reg ->
                                        vm.saveProgramDay(day, sit, paused, dec, reg)
                                    },
                                    onSaveScale = { lvl, spd, prc, ctl, tot ->
                                        vm.saveScaleAssessment(lvl, spd, prc, ctl, tot)
                                    },
                                    onAddDiary = { sit, sig, act, out, brake ->
                                        vm.addDiaryEntry(sit, sig, act, out, brake)
                                    },
                                    onDeleteDiary = { vm.deleteDiaryEntry(it) }
                                )

                                MainTab.WORK -> WorkScreen(
                                    darkThemeEnabled = state.profile.darkThemeEnabled,
                                    soundEnabled = state.profile.soundEnabled,
                                    activeAgeGroup = state.activeAgeGroup,
                                    onChangeAgeGroup = { vm.setAgeGroup(it) },
                                    onToggleTheme = { vm.toggleTheme() },
                                    onToggleSound = { vm.toggleSound() },
                                    onCopiedMessage = {
                                        vm.sound.playSuccess()
                                        vm.showMessage(it)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
