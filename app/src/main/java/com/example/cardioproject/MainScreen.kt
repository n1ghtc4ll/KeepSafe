package com.example.cardioproject

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.cardioproject.anthrodiary.presentation.AnthroDiaryRoute
import com.example.cardioproject.core.navigation.Route
import com.example.cardioproject.core.navigation.TopLevelBackStack
import com.example.cardioproject.workout.presentation.screen.HeartRateMainScreen
import com.example.cardioproject.workout.presentation.screen.WorkoutComparisonScreen
import com.example.cardioproject.workout.presentation.screen.WorkoutDetailsScreen
import com.example.cardioproject.workout.presentation.screen.WorkoutHistoryScreen
import com.example.cardioproject.settings.presentation.screen.SettingsRoute
import com.example.cardioproject.settings.presentation.screen.ProfileBuilderRoute
import com.example.cardioproject.workout.domain.model.WorkoutSettings
import com.example.cardioproject.workout.presentation.screen.WorkoutScreen
import com.example.cardioproject.workout.presentation.screen.WorkoutSettingsScreen
import com.example.cardioproject.workout.presentation.viewmodel.WorkoutDetailsViewModel
import com.example.cardioproject.workout.presentation.viewmodel.WorkoutHistoryViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.java.KoinJavaComponent.inject
import kotlin.collections.listOf

interface TopLevelRoute: Route {
    val icon: ImageVector
}

data object Main: TopLevelRoute {
    override val icon: ImageVector = Icons.Outlined.Home
}

data object WorkoutHistory: TopLevelRoute {
    override val icon: ImageVector = Icons.Outlined.History
}

data object Anthropometric: TopLevelRoute {
    override val icon: ImageVector = Icons.AutoMirrored.Outlined.EventNote
}

data object AddAnthropometric: Route
data object WorkoutSetting: Route
data object Settings: Route
data object DeviceSearch: Route
data class ProfileBuilder(val profileId: String? = null): Route
data class ActiveWorkout(val settings: WorkoutSettings): Route
data class WorkoutDetails(val workoutId: String) : Route
data class WorkoutComparison(val workoutIds: List<String>) : Route

@RequiresPermission(allOf = [
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT
])
@Composable
fun MainScreen() {
    val topLevelBackStack by inject<TopLevelBackStack<Route>>(TopLevelBackStack::class.java)
    val currentRoute = topLevelBackStack.topLevelKey
    val snackbarHost = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        bottomBar = {
            NavigationBar {
                val allTabs = listOf(Main, WorkoutHistory, Anthropometric)

                val visibleTabs = allTabs.filter {
                    route -> !(route == Main && currentRoute == Main)
                }
                visibleTabs.forEach { route ->
                    NavigationBarItem(
                        icon = { Icon(route.icon, null) },
                        selected = currentRoute == route,
                        onClick = { topLevelBackStack.addTopLevel(route) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            onBack = { topLevelBackStack.removeLast() },
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            sceneStrategies = listOf(DialogSceneStrategy()),
            entryProvider = entryProvider {
                entry<Main> {
                    HeartRateMainScreen(
                        onAddMeasurementsClick = { topLevelBackStack.add(AddAnthropometric) },
                        onStartWorkoutClick = { topLevelBackStack.add(WorkoutSetting) },
                        onSettingsClick = { topLevelBackStack.add(Settings) }
                    )
                }
                entry<WorkoutHistory> {
                    val viewModel: WorkoutHistoryViewModel = koinViewModel()
                    val workouts by viewModel.workouts.collectAsState()
                    val tags by viewModel.availableTags.collectAsState()
                    val csvBusy by viewModel.csvBusy.collectAsState()
                    var exportIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

                    val exportCsv = rememberLauncherForActivityResult(
                        ActivityResultContracts.CreateDocument("text/csv")
                    ) { uri ->
                        if (uri != null) viewModel.exportWorkouts(uri.toString(), exportIds)
                        exportIds = emptyList()
                    }
                    val importCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                        if (uri != null) viewModel.importWorkouts(uri.toString())
                    }

                    LaunchedEffect(viewModel) {
                        viewModel.csvMessages.collect { snackbarHost.showSnackbar(it) }
                    }

                    WorkoutHistoryScreen(
                        workouts = workouts,
                        availableTags = tags,
                        onBackClick = { topLevelBackStack.removeLast() },
                        onWorkoutClick = { id ->
                            topLevelBackStack.add(WorkoutDetails(id))
                        },
                        onCompareWorkouts = { ids ->
                            topLevelBackStack.add(WorkoutComparison(ids))
                        },
                        onEditWorkout = { session ->
                            viewModel.saveWorkout(session)
                        },
                        onDeleteWorkout = { session ->
                            viewModel.deleteWorkout(session)
                        },
                        onDeleteWorkouts = { ids ->
                            viewModel.deleteWorkoutsByIds(ids)
                        },
                        onExportWorkouts = { ids ->
                            exportIds = ids
                            exportCsv.launch(if (ids.size == 1) "workout.csv" else "workouts.csv")
                        },
                        onImportWorkouts = { importCsv.launch(arrayOf("*/*")) },
                        csvActionsEnabled = !csvBusy
                    )
                }

                entry<WorkoutComparison> { route ->
                    val viewModel: WorkoutHistoryViewModel = koinViewModel()
                    val comparison = remember(viewModel, route) {
                        viewModel.observeComparison(route.workoutIds)
                    }
                    val workouts by comparison.collectAsState(initial = null)
                    WorkoutComparisonScreen(
                        workouts = workouts,
                        onBackClick = { topLevelBackStack.removeLast() }
                    )
                }

                entry<WorkoutDetails> { route ->
                    val viewModel: WorkoutDetailsViewModel = koinViewModel(
                        parameters = { org.koin.core.parameter.parametersOf(route.workoutId) }
                    )
                    val workout by viewModel.workout.collectAsState()
                    val tags by viewModel.availableTags.collectAsState()
                    val csvBusy by viewModel.csvBusy.collectAsState()
                    val exportCsv = rememberLauncherForActivityResult(
                        ActivityResultContracts.CreateDocument("text/csv")
                    ) { uri ->
                        if (uri != null) viewModel.exportWorkout(uri.toString())
                    }

                    LaunchedEffect(viewModel) {
                        viewModel.csvMessages.collect { snackbarHost.showSnackbar(it) }
                    }

                    workout?.let { loadedWorkout ->
                        WorkoutDetailsScreen(
                            workout = loadedWorkout,
                            onBackClick = { topLevelBackStack.removeLast() },
                            onWorkoutUpdated = viewModel::saveWorkout,
                            availableTags = tags,
                            onExportWorkout = { exportCsv.launch("workout.csv") },
                            csvActionsEnabled = !csvBusy
                        )
                    }
                }
                entry<Anthropometric> {
                    AnthroDiaryRoute(onBackClick = { topLevelBackStack.removeLast() })
                }
                entry<AddAnthropometric> {
                    AnthroDiaryRoute(onBackClick = { topLevelBackStack.removeLast() })
                }
                entry<Settings> {
                    SettingsRoute(
                        onBackClick = { topLevelBackStack.removeLast() },
                        onNavigateToProfileBuilder = { profileId ->
                            topLevelBackStack.add(ProfileBuilder(profileId))
                        }
                    )
                }

                /*entry<DeviceSearch> {
                    DeviceScanBottomSheet(onDismiss = { topLevelBackStack.removeLast() })
                }*/
                entry<ProfileBuilder> { route ->
                    ProfileBuilderRoute(
                        profileId = route.profileId,
                        onNavigateBack = { topLevelBackStack.removeLast() }
                    )
                }

                entry<WorkoutSetting>(
                    metadata = DialogSceneStrategy.dialog(
                        DialogProperties(usePlatformDefaultWidth = false)
                    )
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        WorkoutSettingsScreen(
                            onNavigateToActiveWorkout = { settings ->
                                topLevelBackStack.removeLast()
                                topLevelBackStack.add(ActiveWorkout(settings))
                            },
                            onBackClick = { topLevelBackStack.removeLast() },
                        )
                    }
                }

                entry<ActiveWorkout> { activeWorkout ->
                    WorkoutScreen(
                        settings = activeWorkout.settings,
                        onFinish = {
                            topLevelBackStack.removeLast()
                            topLevelBackStack.addTopLevel(WorkoutHistory)
                        }
                    )
                }
            }
        )
    }
}

@RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT])
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen()
}
