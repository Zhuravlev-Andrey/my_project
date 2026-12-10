package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.di.AppContainer
import com.example.myapplication.ui.catalog.MachineListEvent
import com.example.myapplication.ui.catalog.MachineListScreen
import com.example.myapplication.ui.catalog.MachineListViewModel
import com.example.myapplication.ui.catalog.machineListViewModelFactory

@Composable
fun AppNavHost(container: AppContainer) {
    val viewModel: MachineListViewModel = viewModel(
        factory = machineListViewModelFactory(container.machineRepository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    var showForm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is MachineListEvent.Saved) showForm = false
        }
    }

    MachineListScreen(
        uiState = uiState,
        formState = formState,
        showForm = showForm,
        onAddClick = { showForm = true },
        onDismissForm = { showForm = false },
        onNameChange = viewModel::onNameChange,
        onBaseWeightChange = viewModel::onBaseWeightChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::save,
    )
}
