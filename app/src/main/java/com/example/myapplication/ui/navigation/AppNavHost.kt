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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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

private enum class CatalogScreen {
    MACHINES,
    MACHINE_DETAIL,
    EXERCISES,
    EXERCISE_DETAIL,
}

@Composable
fun AppNavHost(container: AppContainer) {
    var screen by rememberSaveable { mutableStateOf(CatalogScreen.MACHINES) }
    var selectedId by rememberSaveable { mutableStateOf(0L) }

    BackHandler(enabled = screen == CatalogScreen.MACHINE_DETAIL) {
        screen = CatalogScreen.MACHINES
    }
    BackHandler(enabled = screen == CatalogScreen.EXERCISE_DETAIL) {
        screen = CatalogScreen.EXERCISES
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == CatalogScreen.MACHINES ||
                        screen == CatalogScreen.MACHINE_DETAIL,
                    onClick = { screen = CatalogScreen.MACHINES },
                    icon = { Text("Т") },
                    label = { Text("Тренажёры") },
                )
                NavigationBarItem(
                    selected = screen == CatalogScreen.EXERCISES ||
                        screen == CatalogScreen.EXERCISE_DETAIL,
                    onClick = { screen = CatalogScreen.EXERCISES },
                    icon = { Text("У") },
                    label = { Text("Упражнения") },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (screen) {
                CatalogScreen.MACHINES -> MachineListRoute(
                    container = container,
                    onMachineClick = { id ->
                        selectedId = id
                        screen = CatalogScreen.MACHINE_DETAIL
                    },
                    onAddClick = {
                        selectedId = 0L
                        screen = CatalogScreen.MACHINE_DETAIL
                    },
                )

                CatalogScreen.MACHINE_DETAIL -> MachineDetailRoute(
                    container = container,
                    machineId = selectedId,
                    onBack = { screen = CatalogScreen.MACHINES },
                )

                CatalogScreen.EXERCISES -> ExerciseListRoute(
                    container = container,
                    onExerciseClick = { id ->
                        selectedId = id
                        screen = CatalogScreen.EXERCISE_DETAIL
                    },
                    onAddClick = {
                        selectedId = 0L
                        screen = CatalogScreen.EXERCISE_DETAIL
                    },
                )

                CatalogScreen.EXERCISE_DETAIL -> ExerciseDetailRoute(
                    container = container,
                    exerciseId = selectedId,
                    onBack = { screen = CatalogScreen.EXERCISES },
                )
            }
        }
    }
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
    onBack: () -> Unit,
) {
    val viewModel: ExerciseDetailViewModel = viewModel(
        key = "exercise-$exerciseId",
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
            if (event is ExerciseDetailEvent.Deleted) onBack()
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
