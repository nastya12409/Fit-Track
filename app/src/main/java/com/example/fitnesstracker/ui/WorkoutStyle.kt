package com.example.fitnesstracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.fitnesstracker.R
import com.example.fitnesstracker.WorkoutType
import com.example.fitnesstracker.ui.theme.FitColors

// Назва типу тренування з ресурсів
@Composable
fun workoutName(type: String): String = when (type) {
    WorkoutType.GYM.name -> stringResource(R.string.type_gym)
    WorkoutType.RUNNING.name -> stringResource(R.string.type_running)
    WorkoutType.SWIMMING.name -> stringResource(R.string.type_swimming)
    WorkoutType.YOGA.name -> stringResource(R.string.type_yoga)
    WorkoutType.HOME_WORKOUT.name -> stringResource(R.string.type_home)
    WorkoutType.WALKING.name -> stringResource(R.string.type_walking)
    else -> type
}

// Іконка та кольори типу тренування
fun workoutStyle(type: String): CategoryStyle = when (type) {
    WorkoutType.RUNNING.name ->
        CategoryStyle(R.drawable.ic_ft_run, FitColors.Fat, FitColors.FatContainer)
    WorkoutType.SWIMMING.name ->
        CategoryStyle(R.drawable.ic_ft_swim, FitColors.Water, FitColors.WaterContainer)
    WorkoutType.YOGA.name ->
        CategoryStyle(R.drawable.ic_ft_stretch, FitColors.Recovery, FitColors.RecoveryContainer)
    WorkoutType.HOME_WORKOUT.name ->
        CategoryStyle(R.drawable.ic_ft_home, FitColors.Success, FitColors.SuccessContainer)
    WorkoutType.WALKING.name ->
        CategoryStyle(R.drawable.ic_ft_run, FitColors.Carbs, FitColors.SuccessContainer)
    else ->
        CategoryStyle(R.drawable.ic_ft_dumbbell, FitColors.Primary, FitColors.PrimaryContainer)
}
