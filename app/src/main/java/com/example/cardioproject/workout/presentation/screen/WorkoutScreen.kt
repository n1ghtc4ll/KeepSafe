package com.example.cardioproject.workout.presentation.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.cardioproject.workout.service.WorkoutService
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardioproject.core.common.domain.model.TabataProfile
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.core.ui.theme.KeepSafeProjectTheme
import com.example.cardioproject.core.ui.theme.spacing
import com.example.cardioproject.settings.domain.model.HeartRateZone
import com.example.cardioproject.workout.domain.model.WorkoutPhase
import com.example.cardioproject.workout.domain.model.WorkoutSettings
import com.example.cardioproject.workout.presentation.model.ActiveWorkoutUiState
import com.example.cardioproject.workout.presentation.util.getColorForPhase
import com.example.cardioproject.workout.presentation.util.totalReps
import com.example.cardioproject.workout.presentation.util.totalSets
import com.example.cardioproject.workout.presentation.viewmodel.ActiveWorkoutViewModel
import com.example.cardioproject.workout.ui.components.HeartRateCard
import com.example.cardioproject.workout.ui.components.HeartRateChartWithZones
import com.example.cardioproject.workout.ui.components.SaveWorkoutDialog
import org.koin.androidx.compose.koinViewModel

@Composable
fun WorkoutScreen(
    settings: WorkoutSettings,
    viewModel: ActiveWorkoutViewModel = koinViewModel(),
    onFinish: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }
    var isLeavingWorkout by remember { mutableStateOf(false) }

    val dynamicPhaseColor = settings.tabataSetup.getColorForPhase(uiState.currentPhase)
    var previousPhase by remember { mutableStateOf<WorkoutPhase?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isScreenResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isScreenResumed = true
            } else if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                isScreenResumed = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val context = LocalContext.current

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }
        LaunchedEffect(Unit) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    DisposableEffect(settings.title) {
        WorkoutService.start(context, settings.title)
        onDispose {
            WorkoutService.stop(context)
        }
    }

    LaunchedEffect(
        uiState.totalElapsedFormatted,
        uiState.tabataRemainingFormatted,
        uiState.currentHeartRate,
        uiState.currentPhase,
        uiState.currentSet,
        uiState.currentRep,
        isScreenResumed
    ) {
        if (uiState.currentPhase == WorkoutPhase.FINISHED) {
            WorkoutService.stop(context)
        } else {
            val phaseChanged = previousPhase != null && previousPhase != uiState.currentPhase
            previousPhase = uiState.currentPhase

            val shouldAlertPhaseChange = phaseChanged && !isScreenResumed

            val timerText = if (settings.isTabataEnabled) {
                uiState.tabataRemainingFormatted
            } else {
                uiState.totalElapsedFormatted
            }

            val subInfo = if (settings.isTabataEnabled) {
                val totalSets = settings.tabataSetup?.totalSets ?: 1
                val totalReps = settings.tabataSetup?.totalReps ?: 1
                "Круг: ${uiState.currentSet}/$totalSets • Работа: ${uiState.currentRep}/$totalReps"
            } else {
                ""
            }

            val phaseColorInt = if (settings.isTabataEnabled) {
                dynamicPhaseColor.toArgb()
            } else {
                android.graphics.Color.WHITE
            }

            WorkoutService.update(
                context = context,
                isTabataEnabled = settings.isTabataEnabled,
                timerText = timerText,
                subInfo = subInfo,
                heartRate = uiState.currentHeartRate,
                phaseColorInt = phaseColorInt,
                hasPhaseChanged = shouldAlertPhaseChange
            )
        }
    }

    val view = LocalView.current
    DisposableEffect(uiState.keepScreenOn) {
        view.keepScreenOn = uiState.keepScreenOn
        onDispose {
            view.keepScreenOn = false
        }
    }

    // Обработка системного жеста "Назад" / системной кнопки
    BackHandler(enabled = true) {
        if (!showSaveDialog) {
            showSaveDialog = true
            if (!uiState.isPaused) {
                viewModel.togglePause()
            }
        }
    }

    LaunchedEffect(settings) {
        viewModel.startWorkout(settings)
    }

    LaunchedEffect(uiState.currentPhase) {
        if (uiState.currentPhase == WorkoutPhase.FINISHED) {
            WorkoutService.stop(context)
            if (!isLeavingWorkout && !showSaveDialog) {
                showSaveDialog = true
            }
        }
    }

    WorkoutScreenContent(
        uiState = uiState,
        trainingName = settings.title,
        isTabataEnabled = settings.isTabataEnabled,
        tabataThemeColor = dynamicPhaseColor,
        setRepCount = Pair(
            settings.tabataSetup?.totalSets ?: 1,
            settings.tabataSetup?.totalReps ?: 1
        ),
        onBackClick = {
            showSaveDialog = true
            viewModel.togglePause()
        },
        onStopClick = {
            showSaveDialog = true
            viewModel.togglePause()
        },
        onPauseClick = {
            viewModel.togglePause()
        }
    )

    if (showSaveDialog) {
        SaveWorkoutDialog(
            initialTitle = settings.title,
            initialTag = settings.selectedTag?.toUiTag(),
            availableTags = uiState.availableTags,
            onConfirmSave = { newTitle, newTag ->
                isLeavingWorkout = true
                showSaveDialog = false
                WorkoutService.stop(context)
                viewModel.stopWorkout(newTitle, newTag)
                onFinish()
            },
            onDiscard = {
                isLeavingWorkout = true
                showSaveDialog = false
                WorkoutService.stop(context)
                viewModel.discardWorkout()
                onFinish()
            },
            onDismiss = {
                showSaveDialog = false
                if (uiState.currentPhase == WorkoutPhase.FINISHED) {
                    isLeavingWorkout = true
                    WorkoutService.stop(context)
                    viewModel.stopWorkout(settings.title, settings.selectedTag?.toUiTag())
                    onFinish()
                } else {
                    if (uiState.isPaused) {
                        viewModel.togglePause()
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreenContent(
    uiState: ActiveWorkoutUiState,
    trainingName: String,
    isTabataEnabled: Boolean,
    tabataThemeColor: Color,
    setRepCount: Pair<Int, Int>,
    onBackClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    onPauseClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = trainingName,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )

                        Text(
                            text = uiState.totalElapsedFormatted,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            tint = MaterialTheme.colorScheme.onSurface,
                            contentDescription = "Назад"
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            HeartRateCard(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                heartRate = uiState.currentHeartRate,
                zones = uiState.hrZones
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onStopClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Стоп",
                        color = MaterialTheme.colorScheme.onError,
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Button(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isPaused) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (uiState.isPaused) "Продолжить" else "Пауза",
                        color = if (uiState.isPaused) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            if (isTabataEnabled) {
                TabataTimer(
                    //modifier = Modifier.weight(1f),
                    formattedTimeRemaining = uiState.tabataRemainingFormatted,
                    phase = uiState.currentPhase,
                    setInfo = Pair(uiState.currentSet, setRepCount.first),
                    repInfo = Pair(uiState.currentRep, setRepCount.second),
                    themeColor = tabataThemeColor
                )
            }

            HeartRateChartWithZones(
                heartRateHistory = uiState.heartRateHistory,
                phases = uiState.tabataPhaseStarts,
                zones = uiState.hrZones,
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
fun TabataTimer(
    modifier: Modifier = Modifier,
    formattedTimeRemaining: String,
    phase: WorkoutPhase,
    setInfo: Pair<Int, Int>,
    repInfo: Pair<Int, Int>,
    themeColor: Color = Color(TabataProfile.DEFAULT_WORKOUT_COLOR)
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = themeColor,
        contentColor = if (themeColor.luminance() < 0.18f) Color.White else Color.Black,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formattedTimeRemaining,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 110.sp,
                    lineHeight = 116.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-2).sp
                ),
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Работа ${repInfo.first}/${repInfo.second}", style = MaterialTheme.typography.titleMedium)
                Text("Круг ${setInfo.first}/${setInfo.second}", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}



@Preview(showBackground = true, apiLevel = 37)
@Composable
fun WorkoutScreenContentPreview() {
    KeepSafeProjectTheme {
        WorkoutScreenContent(
            uiState = ActiveWorkoutUiState(),
            trainingName = "Название тренировки",
            isTabataEnabled = true,
            tabataThemeColor = Color(TabataProfile.DEFAULT_WORKOUT_COLOR),
            setRepCount = Pair(1, 1)
        )
    }
}
