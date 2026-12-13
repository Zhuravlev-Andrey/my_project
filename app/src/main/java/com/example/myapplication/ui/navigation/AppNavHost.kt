package com.example.myapplication.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.di.AppContainer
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
import com.example.myapplication.ui.history.HistorySessionScreen
import com.example.myapplication.ui.history.HistorySessionViewModel
import com.example.myapplication.ui.history.historySessionViewModelFactory
import com.example.myapplication.ui.more.DataScreen
import com.example.myapplication.ui.more.MoreScreen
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
import com.example.myapplication.ui.program.WorkoutDetailEvent
import com.example.myapplication.ui.program.WorkoutDetailScreen
import com.example.myapplication.ui.program.WorkoutDetailViewModel
import com.example.myapplication.ui.program.WorkoutListEvent
import com.example.myapplication.ui.program.WorkoutListScreen
import com.example.myapplication.ui.program.WorkoutListViewModel
import com.example.myapplication.ui.program.exercisePickerViewModelFactory
import com.example.myapplication.ui.program.workoutDetailViewModelFactory
import com.example.myapplication.ui.program.workoutListViewModelFactory
import com.example.myapplication.ui.workout.WorkoutSessionEvent
import com.example.myapplication.ui.workout.WorkoutSessionScreen
import com.example.myapplication.ui.workout.WorkoutSessionViewModel
import com.example.myapplication.ui.workout.workoutSessionViewModelFactory
import kotlinx.coroutines.launch

private enum class AppScreen {
    WORKOUTS,
    WORKOUT_DETAIL,
    WORKOUT_SESSION,
    HISTORY_SESSION,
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
    var exerciseFormToken by rememberSaveable { mutableStateOf(0) }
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
    BackHandler(enabled = screen == AppScreen.WORKOUT_DETAIL) {
        screen = AppScreen.WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.WORKOUT_SESSION) {
        screen = AppScreen.WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.HISTORY_SESSION) {
        screen = AppScreen.WORKOUTS
    }
    BackHandler(enabled = screen == AppScreen.EXERCISE_PICKER) {
        screen = AppScreen.WORKOUT_DETAIL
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

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == AppScreen.WORKOUTS ||
                        screen == AppScreen.WORKOUT_DETAIL ||
                        screen == AppScreen.WORKOUT_SESSION ||
                        screen == AppScreen.HISTORY_SESSION ||
                        screen == AppScreen.EXERCISE_PICKER,
                    onClick = { screen = AppScreen.WORKOUTS },
                    icon = { Text("Т") },
                    label = { Text(stringResource(R.string.nav_today)) },
                    modifier = Modifier.testTag("nav_today"),
                )
                NavigationBarItem(
                    selected = screen == AppScreen.EXERCISES ||
                        screen == AppScreen.EXERCISE_DETAIL,
                    onClick = { screen = AppScreen.EXERCISES },
                    icon = { Text("У") },
                    label = { Text(stringResource(R.string.nav_exercises)) },
                    modifier = Modifier.testTag("nav_exercises"),
                )
                NavigationBarItem(
                    selected = screen == AppScreen.MACHINES ||
                        screen == AppScreen.MACHINE_DETAIL,
                    onClick = { screen = AppScreen.MACHINES },
                    icon = { Text("С") },
                    label = { Text(stringResource(R.string.nav_machines)) },
                    modifier = Modifier.testTag("nav_machines"),
                )
                NavigationBarItem(
                    selected = screen == AppScreen.RULES ||
                        screen == AppScreen.RULE_DETAIL,
                    onClick = { screen = AppScreen.RULES },
                    icon = { Text("П") },
                    label = { Text(stringResource(R.string.nav_rules)) },
                    modifier = Modifier.testTag("nav_rules"),
                )
                NavigationBarItem(
                    selected = screen == AppScreen.MORE ||
                        screen == AppScreen.PROGRESS ||
                        screen == AppScreen.DATA,
                    onClick = { screen = AppScreen.MORE },
                    icon = { Text("Е") },
                    label = { Text(stringResource(R.string.menu_more)) },
                    modifier = Modifier.testTag("nav_more"),
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (screen) {
                AppScreen.WORKOUTS -> WorkoutListRoute(
                    container = container,
                    onSessionOpened = { id ->
                        selectedSessionId = id
                        screen = AppScreen.WORKOUT_SESSION
                    },
                    onWorkoutClick = { id ->
                        selectedWorkoutId = id
                        screen = AppScreen.WORKOUT_DETAIL
                    },
                    onHistorySessionClick = { id ->
                        selectedHistorySessionId = id
                        screen = AppScreen.HISTORY_SESSION
                    },
                )

                AppScreen.HISTORY_SESSION -> HistorySessionRoute(
                    container = container,
                    sessionId = selectedHistorySessionId,
                    onBack = { screen = AppScreen.WORKOUTS },
                )

                AppScreen.WORKOUT_SESSION -> WorkoutSessionRoute(
                    container = container,
                    sessionId = selectedSessionId,
                    onFinished = { screen = AppScreen.WORKOUTS },
                    onBack = { screen = AppScreen.WORKOUTS },
                )

                AppScreen.WORKOUT_DETAIL -> WorkoutDetailRoute(
                    container = container,
                    workoutId = selectedWorkoutId,
                    onBack = { screen = AppScreen.WORKOUTS },
                    onAddExercise = { screen = AppScreen.EXERCISE_PICKER },
                    onEditExercise = { exerciseId ->
                        selectedId = exerciseId
                        exerciseDetailReturn = AppScreen.WORKOUT_DETAIL
                        pendingWorkoutId = 0L
                        exerciseFormToken += 1
                        screen = AppScreen.EXERCISE_DETAIL
                    },
                )

                AppScreen.EXERCISE_PICKER -> ExercisePickerRoute(
                    container = container,
                    workoutId = selectedWorkoutId,
                    onBack = { screen = AppScreen.WORKOUT_DETAIL },
                    onCreateNew = {
                        selectedId = 0L
                        exerciseDetailReturn = AppScreen.EXERCISE_PICKER
                        pendingWorkoutId = selectedWorkoutId
                        exerciseFormToken += 1
                        screen = AppScreen.EXERCISE_DETAIL
                    },
                    onAdded = { screen = AppScreen.WORKOUT_DETAIL },
                )

                AppScreen.MACHINES -> MachineListRoute(
                    container = container,
                    onMachineClick = { id ->
                        selectedId = id
                        screen = AppScreen.MACHINE_DETAIL
                    },
                    onAddClick = {
                        selectedId = 0L
                        screen = AppScreen.MACHINE_DETAIL
                    },
                )

                AppScreen.MACHINE_DETAIL -> MachineDetailRoute(
                    container = container,
                    machineId = selectedId,
                    onBack = { screen = AppScreen.MACHINES },
                )

                AppScreen.RULES -> RuleListRoute(
                    container = container,
                    onBack = { screen = AppScreen.WORKOUTS },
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
                    onData = { screen = AppScreen.DATA },
                )

                AppScreen.DATA -> DataScreen(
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
                    onSaved = { exerciseId ->
                        val workoutId = pendingWorkoutId
                        if (workoutId != 0L) {
                            pendingWorkoutId = 0L
                            scope.launch {
                                container.programRepository.addExercise(workoutId, exerciseId)
                                screen = AppScreen.WORKOUT_DETAIL
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun WorkoutListRoute(
    container: AppContainer,
    onSessionOpened: (Long) -> Unit,
    onWorkoutClick: (Long) -> Unit,
    onHistorySessionClick: (Long) -> Unit,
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
                is WorkoutListEvent.HistorySessionOpened -> onHistorySessionClick(event.sessionId)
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
        onSelectProgram = viewModel::selectProgram,
        onCreateProgram = viewModel::createProgram,
        onRenameProgram = viewModel::renameProgram,
        onDeleteProgram = viewModel::deleteProgram,
        onCreateWorkout = viewModel::createWorkout,
        onWorkoutClick = onWorkoutClick,
        onHistorySessionClick = viewModel::openHistorySession,
        onRenameWorkout = viewModel::renameWorkout,
        onDeleteWorkout = viewModel::deleteWorkout,
        onMoveWorkout = viewModel::moveWorkout,
        onSetCurrentWorkout = viewModel::setCurrentWorkout,
    )
}

@Composable
private fun WorkoutSessionRoute(
    container: AppContainer,
    sessionId: Long,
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

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is WorkoutSessionEvent.Finished) onFinished()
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
        onMessageShown = viewModel::clearMessage,
        onSaveSet = { exercise, row, weight, reps, existingSetId, startingWeight ->
            viewModel.saveSet(exercise, row, weight, reps, existingSetId, startingWeight)
        },
        onAddSet = viewModel::addSet,
        onCompleteExercise = viewModel::completeExercise,
        onSkipExercise = viewModel::skipExercise,
        onReplaceExercise = viewModel::replaceExercise,
        onApplyRecommendation = viewModel::applyRecommendation,
        onRejectRecommendation = viewModel::rejectRecommendation,
        onFinish = viewModel::finishSession,
        onSaveBodyWeight = viewModel::saveBodyWeight,
        onSkipBodyWeight = viewModel::skipBodyWeight,
        onStopRest = viewModel::stopRestTimer,
        onBack = onBack,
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
private fun WorkoutDetailRoute(
    container: AppContainer,
    workoutId: Long,
    onBack: () -> Unit,
    onAddExercise: () -> Unit,
    onEditExercise: (Long) -> Unit,
) {
    val viewModel: WorkoutDetailViewModel = viewModel(
        key = "workout-$workoutId",
        factory = workoutDetailViewModelFactory(workoutId, container.programRepository),
    )
    val workout by viewModel.workout.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is WorkoutDetailEvent.Deleted) onBack()
        }
    }

    WorkoutDetailScreen(
        workout = workout,
        form = form,
        message = message,
        onMessageShown = viewModel::clearMessage,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onSaveName = viewModel::saveName,
        onAddExercise = onAddExercise,
        onEditExercise = onEditExercise,
        onRemoveExercise = viewModel::removeExercise,
        onMoveExercise = viewModel::moveExercise,
        onDeleteWorkout = viewModel::deleteWorkout,
    )
}

@Composable
private fun ExercisePickerRoute(
    container: AppContainer,
    workoutId: Long,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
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
        onExerciseClick = viewModel::addExercise,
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
        onDeleteMachine = viewModel::deleteMachine,
    )
}

@Composable
private fun MachineDetailRoute(
    container: AppContainer,
    machineId: Long,
    onBack: () -> Unit,
) {
    val viewModel: MachineDetailViewModel = viewModel(
        key = "machine-$machineId",
        factory = machineDetailViewModelFactory(machineId, container.machineRepository),
    )
    val isNew by viewModel.isNew.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val weightOptions by viewModel.weightOptions.collectAsStateWithLifecycle()
    val newWeight by viewModel.newWeight.collectAsStateWithLifecycle()
    val weightError by viewModel.weightError.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is MachineDetailEvent.Deleted) onBack()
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
        onMoveWeight = viewModel::moveWeightOption,
        onDeleteMachine = viewModel::deleteMachine,
    )
}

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
        onDeleteExercise = viewModel::deleteExercise,
    )
}

@Composable
private fun ExerciseDetailRoute(
    container: AppContainer,
    exerciseId: Long,
    formToken: Int,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val viewModel: ExerciseDetailViewModel = viewModel(
        key = "exercise-$exerciseId-$formToken",
        factory = exerciseDetailViewModelFactory(
            exerciseId = exerciseId,
            exerciseRepository = container.exerciseRepository,
            machineRepository = container.machineRepository,
            progressionRuleRepository = container.progressionRuleRepository,
        ),
    )
    val isNew by viewModel.isNew.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val machines by viewModel.machines.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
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
    )
}


@Composable
private fun RuleListRoute(
    container: AppContainer,
    onBack: () -> Unit,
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
        onBack = onBack,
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
    )
}
