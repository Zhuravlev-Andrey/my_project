package com.example.myapplication.ui.navigation

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.data.backup.BackupFileNames
import com.example.myapplication.di.AppContainer
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.components.LocalImeHeight
import com.example.myapplication.ui.catalog.ExerciseDetailEvent
import com.example.myapplication.ui.catalog.ExerciseDetailScreen
import com.example.myapplication.ui.catalog.ExerciseDetailViewModel
import com.example.myapplication.ui.catalog.ExerciseListScreen
import com.example.myapplication.ui.catalog.ExerciseListViewModel
import com.example.myapplication.ui.catalog.MachineDetailEvent
import com.example.myapplication.ui.catalog.MachineDetailScreen
import com.example.myapplication.ui.catalog.MachineDetailViewModel
import com.example.myapplication.ui.catalog.MachineListScreen
import com.example.myapplication.ui.catalog.MachineListViewModel
import com.example.myapplication.ui.catalog.exerciseDetailViewModelFactory
import com.example.myapplication.ui.catalog.exerciseListViewModelFactory
import com.example.myapplication.ui.catalog.machineDetailViewModelFactory
import com.example.myapplication.ui.catalog.machineListViewModelFactory
import com.example.myapplication.ui.history.CompletedWorkoutsScreen
import com.example.myapplication.ui.history.CompletedWorkoutsViewModel
import com.example.myapplication.ui.history.HistorySessionScreen
import com.example.myapplication.ui.history.HistorySessionViewModel
import com.example.myapplication.ui.history.completedWorkoutsViewModelFactory
import com.example.myapplication.ui.history.historySessionViewModelFactory
import com.example.myapplication.ui.more.DataEvent
import com.example.myapplication.ui.more.DataScreen
import com.example.myapplication.ui.more.DataViewModel
import com.example.myapplication.ui.more.MoreScreen
import com.example.myapplication.ui.more.dataViewModelFactory
import com.example.myapplication.ui.progress.ProgressScreen
import com.example.myapplication.ui.progress.ProgressViewModel
import com.example.myapplication.ui.progress.progressViewModelFactory
import com.example.myapplication.ui.progression.RuleDetailEvent
import com.example.myapplication.ui.progression.RuleDetailScreen
import com.example.myapplication.ui.progression.RuleDetailViewModel
import com.example.myapplication.ui.progression.RuleListEvent
import com.example.myapplication.ui.progression.RuleListScreen
import com.example.myapplication.ui.progression.RuleListViewModel
import com.example.myapplication.ui.progression.ruleDetailViewModelFactory
import com.example.myapplication.ui.progression.ruleListViewModelFactory
import com.example.myapplication.ui.program.ExercisePickerEvent
import com.example.myapplication.ui.program.ExercisePickerScreen
import com.example.myapplication.ui.program.ExercisePickerViewModel
import com.example.myapplication.ui.program.WorkoutListEvent
import com.example.myapplication.ui.program.WorkoutListScreen
import com.example.myapplication.ui.program.WorkoutListViewModel
import com.example.myapplication.ui.program.exercisePickerViewModelFactory
import com.example.myapplication.ui.program.workoutListViewModelFactory
import com.example.myapplication.ui.workout.SessionStatusMessage
import com.example.myapplication.ui.workout.WorkoutSessionEvent
import com.example.myapplication.ui.workout.WorkoutSessionScreen
import com.example.myapplication.ui.workout.WorkoutSessionViewModel
import com.example.myapplication.ui.workout.workoutSessionViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

private enum class AppScreen {
    WORKOUTS,
    WORKOUT_SESSION,
    HISTORY_SESSION,
    COMPLETED_WORKOUTS,
    EXERCISE_PICKER,
    MACHINES,
    MACHINE_DETAIL,
    EXERCISES,
    EXERCISE_DETAIL,
    RULES,
    RULE_DETAIL,
    MORE,
    PROGRESS,
    DATA,
}

@Composable
fun AppNavHost(container: AppContainer) {
    var screen by rememberSaveable { mutableStateOf(AppScreen.WORKOUTS) }
    var selectedId by rememberSaveable { mutableStateOf(0L) }
    var selectedWorkoutId by rememberSaveable { mutableStateOf(0L) }
    var selectedSessionId by rememberSaveable { mutableStateOf(0L) }
    var selectedHistorySessionId by rememberSaveable { mutableStateOf(0L) }
    var exerciseDetailReturn by rememberSaveable { mutableStateOf(AppScreen.EXERCISES) }
    var pendingWorkoutId by rememberSaveable { mutableStateOf(0L) }
    var showSessionExercisePicker by rememberSaveable { mutableStateOf(false) }
    var exerciseFormToken by rememberSaveable { mutableStateOf(0) }
    var machineFormToken by rememberSaveable { mutableStateOf(0) }
    var selectedRuleId by rememberSaveable { mutableStateOf(0L) }
    var ruleFormToken by rememberSaveable { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = screen == AppScreen.MACHINE_DETAIL) {
        screen = AppScreen.MACHINES
    }
    BackHandler(enabled = screen == AppScreen.EXERCISE_DETAIL) {
        pendingWorkoutId = 0L
        screen = exerciseDetailReturn
    }
    BackHandler(enabled = screen == AppScreen.WORKOUT_SESSION) {
        showSessionExercisePicker = false
        screen = AppScreen.WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.HISTORY_SESSION) {
        screen = AppScreen.COMPLETED_WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.COMPLETED_WORKOUTS) {
        screen = AppScreen.MORE
    }
    BackHandler(enabled = screen == AppScreen.EXERCISE_PICKER) {
        screen = AppScreen.WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.RULE_DETAIL) {
        screen = AppScreen.RULES
    }
    BackHandler(enabled = screen == AppScreen.PROGRESS) {
        screen = AppScreen.MORE
    }
    BackHandler(enabled = screen == AppScreen.DATA) {
        screen = AppScreen.MORE
    }

    val imeHeight = with(LocalDensity.current) { WindowInsets.ime.getBottom(this).toDp() }
    val imeVisible = imeHeight > 0.dp
    CompositionLocalProvider(LocalImeHeight provides imeHeight) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!imeVisible) {
                    AppBottomBar {
                    AppNavItem(
                        selected = screen == AppScreen.WORKOUTS ||
                            screen == AppScreen.WORKOUT_SESSION ||
                            screen == AppScreen.EXERCISE_PICKER,
                        onClick = { screen = AppScreen.WORKOUTS },
                        iconRes = R.drawable.ic_exercise,
                        label = stringResource(R.string.nav_today),
                        testTag = "nav_today",
                    )
                    AppNavItem(
                        selected = screen == AppScreen.EXERCISES ||
                            screen == AppScreen.EXERCISE_DETAIL,
                        onClick = { screen = AppScreen.EXERCISES },
                        iconRes = R.drawable.ic_self_improvement,
                        label = stringResource(R.string.nav_exercises),
                        testTag = "nav_exercises",
                    )
                    AppNavItem(
                        selected = screen == AppScreen.MACHINES ||
                            screen == AppScreen.MACHINE_DETAIL,
                        onClick = { screen = AppScreen.MACHINES },
                        iconRes = R.drawable.ic_construction,
                        label = stringResource(R.string.nav_machines),
                        testTag = "nav_machines",
                    )
                    AppNavItem(
                        selected = screen == AppScreen.RULES ||
                            screen == AppScreen.RULE_DETAIL,
                        onClick = { screen = AppScreen.RULES },
                        iconRes = R.drawable.ic_calculate,
                        label = stringResource(R.string.nav_rules),
                        testTag = "nav_rules",
                    )
                    AppNavItem(
                        selected = screen == AppScreen.MORE ||
                            screen == AppScreen.PROGRESS ||
                            screen == AppScreen.DATA ||
                            screen == AppScreen.COMPLETED_WORKOUTS ||
                            screen == AppScreen.HISTORY_SESSION,
                        onClick = { screen = AppScreen.MORE },
                        iconRes = R.drawable.ic_more_horiz,
                        label = stringResource(R.string.menu_more),
                        testTag = "nav_more",
                    )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .consumeWindowInsets(WindowInsets.navigationBars),
            ) {
                when (screen) {
                    AppScreen.WORKOUTS -> WorkoutListRoute(
                        container = container,
                        onSessionOpened = { id ->
                            selectedSessionId = id
                            showSessionExercisePicker = false
                            screen = AppScreen.WORKOUT_SESSION
                        },
                        onAddExercise = { workoutId ->
                            selectedWorkoutId = workoutId
                            screen = AppScreen.EXERCISE_PICKER
                        },
                        onEditExercise = { workoutId, exerciseId ->
                            selectedWorkoutId = workoutId
                            selectedId = exerciseId
                            exerciseDetailReturn = AppScreen.WORKOUTS
                            pendingWorkoutId = 0L
                            exerciseFormToken += 1
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                    )

                    AppScreen.HISTORY_SESSION -> HistorySessionRoute(
                        container = container,
                        sessionId = selectedHistorySessionId,
                        onBack = { screen = AppScreen.COMPLETED_WORKOUTS },
                    )

                    AppScreen.WORKOUT_SESSION -> WorkoutSessionRoute(
                        container = container,
                        sessionId = selectedSessionId,
                        showExercisePicker = showSessionExercisePicker,
                        onExercisePickerVisibleChange = { showSessionExercisePicker = it },
                        onExerciseClick = { exerciseId ->
                            selectedId = exerciseId
                            exerciseDetailReturn = AppScreen.WORKOUT_SESSION
                            pendingWorkoutId = 0L
                            exerciseFormToken += 1
                            showSessionExercisePicker = true
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                        onFinished = {
                            showSessionExercisePicker = false
                            screen = AppScreen.WORKOUTS
                        },
                        onBack = {
                            showSessionExercisePicker = false
                            screen = AppScreen.WORKOUTS
                        },
                    )

                    AppScreen.EXERCISE_PICKER -> ExercisePickerRoute(
                        container = container,
                        workoutId = selectedWorkoutId,
                        onBack = { screen = AppScreen.WORKOUTS },
                        onCreateNew = {
                            selectedId = 0L
                            exerciseDetailReturn = AppScreen.EXERCISE_PICKER
                            pendingWorkoutId = selectedWorkoutId
                            exerciseFormToken += 1
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                        onExerciseClick = { exerciseId ->
                            selectedId = exerciseId
                            exerciseDetailReturn = AppScreen.EXERCISE_PICKER
                            pendingWorkoutId = 0L
                            exerciseFormToken += 1
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                        onAdded = { screen = AppScreen.WORKOUTS },
                    )

                    AppScreen.MACHINES -> MachineListRoute(
                        container = container,
                        onMachineClick = { id ->
                            selectedId = id
                            machineFormToken += 1
                            screen = AppScreen.MACHINE_DETAIL
                        },
                        onAddClick = {
                            selectedId = 0L
                            machineFormToken += 1
                            screen = AppScreen.MACHINE_DETAIL
                        },
                    )

                    AppScreen.MACHINE_DETAIL -> MachineDetailRoute(
                        container = container,
                        machineId = selectedId,
                        formToken = machineFormToken,
                        onBack = { screen = AppScreen.MACHINES },
                    )

                    AppScreen.RULES -> RuleListRoute(
                        container = container,
                        onCreate = {
                            selectedRuleId = 0L
                            ruleFormToken += 1
                            screen = AppScreen.RULE_DETAIL
                        },
                        onOpen = { id ->
                            selectedRuleId = id
                            ruleFormToken += 1
                            screen = AppScreen.RULE_DETAIL
                        },
                    )

                    AppScreen.RULE_DETAIL -> RuleDetailRoute(
                        container = container,
                        ruleId = selectedRuleId,
                        formToken = ruleFormToken,
                        onBack = { screen = AppScreen.RULES },
                    )

                    AppScreen.EXERCISES -> ExerciseListRoute(
                        container = container,
                        onExerciseClick = { id ->
                            selectedId = id
                            exerciseDetailReturn = AppScreen.EXERCISES
                            pendingWorkoutId = 0L
                            exerciseFormToken += 1
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                        onAddClick = {
                            selectedId = 0L
                            exerciseDetailReturn = AppScreen.EXERCISES
                            pendingWorkoutId = 0L
                            exerciseFormToken += 1
                            screen = AppScreen.EXERCISE_DETAIL
                        },
                    )

                    AppScreen.MORE -> MoreScreen(
                        onProgress = { screen = AppScreen.PROGRESS },
                        onCompleted = { screen = AppScreen.COMPLETED_WORKOUTS },
                        onData = { screen = AppScreen.DATA },
                    )

                    AppScreen.COMPLETED_WORKOUTS -> CompletedWorkoutsRoute(
                        container = container,
                        onSessionClick = { id ->
                            selectedHistorySessionId = id
                            screen = AppScreen.HISTORY_SESSION
                        },
                        onBack = { screen = AppScreen.MORE },
                    )

                    AppScreen.DATA -> DataRoute(
                        container = container,
                        onBack = { screen = AppScreen.MORE },
                    )

                    AppScreen.PROGRESS -> ProgressRoute(
                        container = container,
                        onBack = { screen = AppScreen.MORE },
                    )

                    AppScreen.EXERCISE_DETAIL -> ExerciseDetailRoute(
                        container = container,
                        exerciseId = selectedId,
                        formToken = exerciseFormToken,
                        onBack = {
                            pendingWorkoutId = 0L
                            screen = exerciseDetailReturn
                        },
                        onOpenMachines = {
                            pendingWorkoutId = 0L
                            screen = AppScreen.MACHINES
                        },
                        onOpenRules = {
                            pendingWorkoutId = 0L
                            screen = AppScreen.RULES
                        },
                        onSaved = { exerciseId ->
                            val workoutId = pendingWorkoutId
                            if (workoutId != 0L) {
                                pendingWorkoutId = 0L
                                scope.launch {
                                    container.programRepository.addExercise(workoutId, exerciseId)
                                    screen = AppScreen.WORKOUTS
                                }
                            } else {
                                screen = exerciseDetailReturn
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBottomBar(content: @Composable RowScope.() -> Unit) {
    Surface(
        color = NavigationBarDefaults.containerColor,
        tonalElevation = NavigationBarDefaults.Elevation,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .defaultMinSize(minHeight = 80.dp)
                .selectableGroup(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun RowScope.AppNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    iconRes: Int,
    label: String,
    testTag: String,
) {
    val fontScale = LocalDensity.current.fontScale
    val maxLines = if (fontScale >= 1.5f) 2 else 1
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = maxLines,
                softWrap = maxLines > 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
            )
        },
        modifier = Modifier.testTag(testTag),
    )
}

@Composable
private fun WorkoutListRoute(
    container: AppContainer,
    onSessionOpened: (Long) -> Unit,
    onAddExercise: (Long) -> Unit,
    onEditExercise: (Long, Long) -> Unit,
) {
    val viewModel: WorkoutListViewModel = viewModel(
        factory = workoutListViewModelFactory(
            container.programRepository,
            container.workoutRepository,
            container.historyRepository,
        ),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val openSession by viewModel.openSession.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is WorkoutListEvent.SessionOpened -> onSessionOpened(event.sessionId)
            }
        }
    }

    WorkoutListScreen(
        uiState = uiState,
        openSession = openSession,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onStartWorkout = viewModel::startWorkout,
        onContinueSession = viewModel::openCurrentSession,
        onDeleteOpenSession = viewModel::deleteOpenSession,
        onSelectWorkout = viewModel::selectWorkout,
        onCreateWorkout = viewModel::createWorkout,
        onRenameWorkout = viewModel::renameWorkout,
        onDeleteWorkout = viewModel::deleteWorkout,
        onMoveWorkout = viewModel::moveWorkout,
        onSetCurrentWorkout = viewModel::setCurrentWorkout,
        onAddExercise = onAddExercise,
        onEditExercise = onEditExercise,
        onRemoveExercise = viewModel::removeExercise,
        onMoveExercise = viewModel::moveExercise,
        exerciseHistory = uiState.exerciseHistory,
    )
}

@Composable
private fun WorkoutSessionRoute(
    container: AppContainer,
    sessionId: Long,
    showExercisePicker: Boolean,
    onExercisePickerVisibleChange: (Boolean) -> Unit,
    onExerciseClick: (Long) -> Unit,
    onFinished: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: WorkoutSessionViewModel = viewModel(
        key = "session-$sessionId",
        factory = workoutSessionViewModelFactory(
            sessionId = sessionId,
            workoutRepository = container.workoutRepository,
            exerciseRepository = container.exerciseRepository,
            historyRepository = container.historyRepository,
            progressionRepository = container.progressionRepository,
            machineRepository = container.machineRepository,
        ),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val restStartedAt by viewModel.restStartedAt.collectAsStateWithLifecycle()
    val restSeconds by viewModel.restSeconds.collectAsStateWithLifecycle()
    val pendingBodyWeight by viewModel.pendingBodyWeight.collectAsStateWithLifecycle()
    val exerciseHistory by viewModel.exerciseHistory.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    var statusMessage by remember { mutableStateOf<SessionStatusMessage?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                WorkoutSessionEvent.Finished -> onFinished()
                is WorkoutSessionEvent.StatusMessage -> statusMessage = event.message
            }
        }
    }

    WorkoutSessionScreen(
        uiState = uiState,
        message = message,
        exercises = exercises,
        restStartedAt = restStartedAt,
        restSeconds = restSeconds,
        pendingBodyWeight = pendingBodyWeight,
        exerciseHistory = exerciseHistory,
        recommendations = recommendations,
        statusMessage = statusMessage,
        onStatusMessageShown = { statusMessage = null },
        onMessageShown = viewModel::clearMessage,
        onSaveSet = viewModel::saveSet,
        onSaveMax = { exercise, maxWeightKg ->
            viewModel.saveExerciseMax(exercise.id, maxWeightKg)
        },
        onAddSet = viewModel::addSet,
        onCompleteExercise = viewModel::completeExercise,
        onSkipExercise = viewModel::skipExercise,
        onAddExercise = viewModel::addExercise,
        onSelectExercise = viewModel::selectExercise,
        onUpdateDescription = viewModel::updateDescription,
        onDeleteSet = viewModel::deleteSet,
        onApplyRecommendation = viewModel::applyRecommendation,
        onRejectRecommendation = viewModel::rejectRecommendation,
        onFinish = viewModel::finishSession,
        onSaveBodyWeight = viewModel::saveBodyWeight,
        onSkipBodyWeight = viewModel::skipBodyWeight,
        onStopRest = viewModel::stopRestTimer,
        onBack = onBack,
        showExercisePicker = showExercisePicker,
        onExercisePickerVisibleChange = onExercisePickerVisibleChange,
        onExerciseClick = onExerciseClick,
    )
}

@Composable
private fun HistorySessionRoute(
    container: AppContainer,
    sessionId: Long,
    onBack: () -> Unit,
) {
    val viewModel: HistorySessionViewModel = viewModel(
        key = "history-$sessionId",
        factory = historySessionViewModelFactory(sessionId, container.historyRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistorySessionScreen(uiState = uiState, onBack = onBack)
}

@Composable
private fun CompletedWorkoutsRoute(
    container: AppContainer,
    onSessionClick: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val viewModel: CompletedWorkoutsViewModel = viewModel(
        factory = completedWorkoutsViewModelFactory(
            container.historyRepository,
            container.workoutRepository,
        ),
    )
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    CompletedWorkoutsScreen(
        sessions = sessions,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onDeleteSession = viewModel::deleteSession,
        onSessionClick = onSessionClick,
        onBack = onBack,
    )
}

@Composable
private fun DataRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: DataViewModel = viewModel(
        factory = dataViewModelFactory(
            container.workoutRepository,
            container.progressionRepository,
            container.historyRepository,
            container.backupRepository,
        ),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val saveFileError = stringResource(R.string.error_save_file)
    var pendingExportUri by remember { mutableStateOf<Uri?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            pendingExportUri = uri
            viewModel.exportData()
        }
    }
    val openDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { container.backupFileStore.read(uri) }
                }
                result
                    .onSuccess { viewModel.previewImport(it) }
                    .onFailure { viewModel.reportImportReadError() }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DataEvent.ExportReady -> {
                    val uri = pendingExportUri
                    pendingExportUri = null
                    if (uri == null) {
                        viewModel.finishExport(false, saveFileError)
                    } else {
                        val result = withContext(Dispatchers.IO) {
                            runCatching { container.backupFileStore.write(uri, event.json) }
                        }
                        viewModel.finishExport(result.isSuccess, result.exceptionOrNull()?.message)
                    }
                }
            }
        }
    }

    DataScreen(
        completedSessionsCount = uiState.completedSessionsCount,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onExport = { createDocumentLauncher.launch(BackupFileNames.defaultName()) },
        onImport = { openDocumentLauncher.launch(arrayOf("application/json")) },
        onConfirmImport = viewModel::confirmImport,
        onCancelImport = viewModel::cancelImport,
        onClearCompletedSessions = viewModel::clearCompletedSessions,
        onClearBodyWeights = viewModel::clearBodyWeights,
        onResetProgress = viewModel::resetProgress,
        onBack = onBack,
        isBusy = uiState.isBusy,
        pendingImportTotal = uiState.pendingImportTotal,
    )
}

@Composable
private fun ExercisePickerRoute(
    container: AppContainer,
    workoutId: Long,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onExerciseClick: (Long) -> Unit,
    onAdded: () -> Unit,
) {
    val viewModel: ExercisePickerViewModel = viewModel(
        key = "picker-$workoutId",
        factory = exercisePickerViewModelFactory(
            workoutId = workoutId,
            programRepository = container.programRepository,
            exerciseRepository = container.exerciseRepository,
        ),
    )
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is ExercisePickerEvent.Added) onAdded()
        }
    }

    ExercisePickerScreen(
        exercises = exercises,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onBack = onBack,
        onExerciseClick = onExerciseClick,
        onAddExercise = viewModel::addExercise,
        onCreateNew = onCreateNew,
    )
}

@Composable
private fun MachineListRoute(
    container: AppContainer,
    onMachineClick: (Long) -> Unit,
    onAddClick: () -> Unit,
) {
    val viewModel: MachineListViewModel = viewModel(
        factory = machineListViewModelFactory(container.machineRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    MachineListScreen(
        uiState = uiState,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onMachineClick = onMachineClick,
        onAddClick = onAddClick,
    )
}

@Composable
private fun MachineDetailRoute(
    container: AppContainer,
    machineId: Long,
    formToken: Int,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: MachineDetailViewModel = viewModel(
        key = "machine-$machineId-$formToken",
        factory = machineDetailViewModelFactory(
            machineId = machineId,
            repository = container.machineRepository,
            photoProcessor = container.machinePhotoProcessor,
        ),
    )
    val isNew by viewModel.isNew.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val weightOptions by viewModel.weightOptions.collectAsStateWithLifecycle()
    val newWeight by viewModel.newWeight.collectAsStateWithLifecycle()
    val weightError by viewModel.weightError.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val readError = stringResource(R.string.error_photo_read)
    val tooLargeError = stringResource(R.string.error_photo_too_large)
    val cameraError = stringResource(R.string.error_camera_unavailable)
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { readPhotoBytes(context, uri, readError, tooLargeError) }
                }
                result
                    .onSuccess { bytes -> viewModel.onPhotoSelected(bytes) }
                    .onFailure { error ->
                        viewModel.onPhotoError(error.message ?: readError)
                    }
            }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        val path = pendingCameraPath
        val uri = pendingCameraUri
        pendingCameraPath = null
        pendingCameraUri = null
        scope.launch {
            val result = if (success && uri != null) {
                withContext(Dispatchers.IO) {
                    runCatching {
                        readPhotoBytes(context, Uri.parse(uri), readError, tooLargeError)
                    }
                }
            } else {
                null
            }
            if (path != null) {
                withContext(Dispatchers.IO) { runCatching { File(path).delete() } }
            }
            result
                ?.onSuccess { bytes -> viewModel.onPhotoSelected(bytes) }
                ?.onFailure { error -> viewModel.onPhotoError(error.message ?: readError) }
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "machine_photos")
            val cutoff = System.currentTimeMillis() - STALE_CAMERA_FILE_MILLIS
            dir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) runCatching { file.delete() }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                MachineDetailEvent.Deleted -> onBack()
                MachineDetailEvent.Saved -> onBack()
            }
        }
    }

    MachineDetailScreen(
        isNew = isNew,
        form = form,
        weightOptions = weightOptions,
        newWeight = newWeight,
        weightError = weightError,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onBaseWeightChange = viewModel::onBaseWeightChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
        onNewWeightChange = viewModel::onNewWeightChange,
        onAddWeight = viewModel::addWeightOption,
        onUpdateWeight = viewModel::updateWeightOption,
        onDeleteWeight = viewModel::deleteWeightOption,
        onDeleteMachine = viewModel::deleteMachine,
        onPickPhotoFromGallery = {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onTakePhoto = {
            val launched = runCatching {
                val dir = File(context.cacheDir, "machine_photos")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
                pendingCameraPath = file.absolutePath
                pendingCameraUri = uri.toString()
                cameraLauncher.launch(uri)
            }
            if (launched.isFailure) {
                pendingCameraPath?.let { File(it).delete() }
                pendingCameraPath = null
                pendingCameraUri = null
                viewModel.onPhotoError(cameraError)
            }
        },
        onDeletePhoto = viewModel::deletePhoto,
    )
}

private fun readPhotoBytes(
    context: Context,
    uri: Uri,
    readError: String,
    tooLargeError: String,
    limitBytes: Int = MAX_PHOTO_INPUT_BYTES,
): ByteArray {
    val stream = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException(readError)
    stream.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > limitBytes) {
                throw IllegalArgumentException(tooLargeError)
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }
}

private const val STALE_CAMERA_FILE_MILLIS = 24 * 60 * 60 * 1000L
private const val MAX_PHOTO_INPUT_BYTES = 20 * 1024 * 1024

@Composable
private fun ExerciseListRoute(
    container: AppContainer,
    onExerciseClick: (Long) -> Unit,
    onAddClick: () -> Unit,
) {
    val viewModel: ExerciseListViewModel = viewModel(
        factory = exerciseListViewModelFactory(container.exerciseRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    ExerciseListScreen(
        uiState = uiState,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onExerciseClick = onExerciseClick,
        onAddClick = onAddClick,
    )
}

@Composable
private fun ExerciseDetailRoute(
    container: AppContainer,
    exerciseId: Long,
    formToken: Int,
    onBack: () -> Unit,
    onOpenMachines: () -> Unit,
    onOpenRules: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val viewModel: ExerciseDetailViewModel = viewModel(
        key = "exercise-$exerciseId-$formToken",
        factory = exerciseDetailViewModelFactory(
            exerciseId = exerciseId,
            exerciseRepository = container.exerciseRepository,
            machineRepository = container.machineRepository,
            progressionRuleRepository = container.progressionRuleRepository,
            historyRepository = container.historyRepository,
        ),
    )
    val isNew by viewModel.isNew.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val machines by viewModel.machines.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val weightOptions by viewModel.weightOptions.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ExerciseDetailEvent.Deleted -> onBack()
                is ExerciseDetailEvent.Saved -> onSaved(event.exerciseId)
            }
        }
    }

    ExerciseDetailScreen(
        isNew = isNew,
        form = form,
        machines = machines,
        rules = rules,
        weightOptions = weightOptions,
        history = history,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onTechniqueChange = viewModel::onTechniqueChange,
        onRestSecondsChange = viewModel::onRestSecondsChange,
        onMachineChange = viewModel::onMachineChange,
        onRuleChange = viewModel::onRuleChange,
        onSave = viewModel::save,
        onDelete = viewModel::deleteExercise,
        onOpenMachines = onOpenMachines,
        onOpenRules = onOpenRules,
    )
}


@Composable
private fun RuleListRoute(
    container: AppContainer,
    onCreate: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    val viewModel: RuleListViewModel = viewModel(
        factory = ruleListViewModelFactory(container.progressionRuleRepository),
    )
    val rules by viewModel.rules.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RuleListEvent.Create -> onCreate()
                is RuleListEvent.Open -> onOpen(event.ruleId)
            }
        }
    }

    RuleListScreen(
        rules = rules,
        onCreate = viewModel::create,
        onOpen = viewModel::open,
    )
}

@Composable
private fun RuleDetailRoute(
    container: AppContainer,
    ruleId: Long,
    formToken: Int,
    onBack: () -> Unit,
) {
    val viewModel: RuleDetailViewModel = viewModel(
        key = "rule-$ruleId-$formToken",
        factory = ruleDetailViewModelFactory(ruleId, container.progressionRuleRepository),
    )
    val isNew by viewModel.isNew.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RuleDetailEvent.Deleted -> onBack()
                is RuleDetailEvent.Saved -> onBack()
            }
        }
    }

    RuleDetailScreen(
        isNew = isNew,
        form = form,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onSuccessesChange = viewModel::onSuccessesChange,
        onRowChange = viewModel::onRowChange,
        onRowKindChange = viewModel::onRowKindChange,
        onAddRow = viewModel::addRow,
        onRemoveRow = viewModel::removeRow,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
    )
}

@Composable
private fun ProgressRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel: ProgressViewModel = viewModel(
        factory = progressViewModelFactory(container.progressionRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProgressScreen(
        uiState = uiState,
        onBack = onBack,
        onSelectExercise = viewModel::selectExercise,
        onSelectTab = viewModel::selectTab,
        onSelectPeriod = viewModel::selectPeriod,
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BottomNavigationPreview() {
    MyApplicationTheme {
        AppBottomBar {
            AppNavItem(
                selected = true,
                onClick = {},
                iconRes = R.drawable.ic_exercise,
                label = stringResource(R.string.nav_today),
                testTag = "preview_nav_today",
            )
            AppNavItem(
                selected = false,
                onClick = {},
                iconRes = R.drawable.ic_self_improvement,
                label = stringResource(R.string.nav_exercises),
                testTag = "preview_nav_exercises",
            )
            AppNavItem(
                selected = false,
                onClick = {},
                iconRes = R.drawable.ic_construction,
                label = stringResource(R.string.nav_machines),
                testTag = "preview_nav_machines",
            )
            AppNavItem(
                selected = false,
                onClick = {},
                iconRes = R.drawable.ic_calculate,
                label = stringResource(R.string.nav_rules),
                testTag = "preview_nav_rules",
            )
            AppNavItem(
                selected = false,
                onClick = {},
                iconRes = R.drawable.ic_more_horiz,
                label = stringResource(R.string.menu_more),
                testTag = "preview_nav_more",
            )
        }
    }
}
