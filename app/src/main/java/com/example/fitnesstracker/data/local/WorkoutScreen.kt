package com.example.fitnesstracker

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.fitnesstracker.ui.theme.FitSlate
import org.koin.androidx.compose.koinViewModel

// Назва типу тренування з ресурсів
@Composable
private fun typeLabel(type: String): String = when (type) {
    WorkoutType.GYM.name -> stringResource(R.string.type_gym)
    WorkoutType.RUNNING.name -> stringResource(R.string.type_running)
    WorkoutType.SWIMMING.name -> stringResource(R.string.type_swimming)
    WorkoutType.YOGA.name -> stringResource(R.string.type_yoga)
    WorkoutType.HOME_WORKOUT.name -> stringResource(R.string.type_home)
    WorkoutType.WALKING.name -> stringResource(R.string.type_walking)
    else -> type
}

// Емодзі для типу тренування
private fun typeEmoji(type: String): String = when (type) {
    WorkoutType.GYM.name -> "🏋️"
    WorkoutType.RUNNING.name -> "🏃"
    WorkoutType.SWIMMING.name -> "🏊"
    WorkoutType.YOGA.name -> "🧘"
    WorkoutType.HOME_WORKOUT.name -> "🏠"
    WorkoutType.WALKING.name -> "🚶"
    else -> "💪"
}

// Екран «Тренування»: форма + статистика + історія
@Composable
fun WorkoutScreen(
    navController: NavController,
    viewModel: WorkoutViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        emoji = "🏋️",
        title = stringResource(R.string.workout_title),
        subtitle = stringResource(R.string.workout_today, uiState.date),
        accent = FitSlate,
        onBack = { navController.popBackStack() }
    ) {
        //  Вибір типу тренування
        Text(
            text = stringResource(R.string.workout_type),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            WorkoutType.entries.forEach { type ->
                FilterChip(
                    selected = uiState.type == type,
                    onClick = { viewModel.onTypeChange(type) },
                    label = { Text(typeLabel(type.name)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FitSlate.copy(alpha = 0.15f),
                        selectedLabelColor = FitSlate
                    )
                )
            }
        }

        //  Поля форми
        AppField(
            value = uiState.duration,
            onValueChange = viewModel::onDurationChange,
            label = stringResource(R.string.workout_duration),
            modifier = Modifier.fillMaxWidth()
        )
        AppField(
            value = uiState.notes,
            onValueChange = viewModel::onNotesChange,
            label = stringResource(R.string.workout_notes),
            singleLine = false,
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        // Повідомлення про помилку валідації
        uiState.errorRes?.let { res ->
            Text(
                text = stringResource(res),
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        AccentButton(
            text = stringResource(R.string.workout_add),
            accent = FitSlate,
            onClick = viewModel::addWorkout
        )

        //  Статистика за весь час
        StatsCard(accent = FitSlate, title = stringResource(R.string.workout_stats)) {
            Text(
                text = stringResource(
                    R.string.workout_stats_line,
                    uiState.totalWorkouts,
                    uiState.totalMinutes,
                    uiState.avgMinutes
                ),
                fontSize = 14.sp
            )
        }

        //  Історія тренувань
        SectionTitle(stringResource(R.string.workout_history), FitSlate)

        if (uiState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.workout_empty),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            uiState.entries.forEach { entry ->
                AppCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = typeEmoji(entry.type), fontSize = 24.sp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        ) {
                            Text(
                                text = typeLabel(entry.type),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = stringResource(
                                    R.string.workout_line,
                                    entry.date,
                                    entry.durationMinutes
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (entry.notes.isNotBlank()) {
                                Text(
                                    text = entry.notes,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = { viewModel.deleteWorkout(entry.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = FitSlate)
                        ) {
                            Text(stringResource(R.string.workout_delete))
                        }
                    }
                }
            }
        }
    }
}