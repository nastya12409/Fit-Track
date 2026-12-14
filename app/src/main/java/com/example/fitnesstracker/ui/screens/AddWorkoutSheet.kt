package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.WorkoutType
import com.example.fitnesstracker.ui.viewmodel.WorkoutUiState
import com.example.fitnesstracker.ui.viewmodel.WorkoutViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.ui.components.FilterChips
import com.example.fitnesstracker.ui.components.FitSheet
import com.example.fitnesstracker.ui.components.FitTextField
import com.example.fitnesstracker.ui.components.Limits
import com.example.fitnesstracker.ui.components.SaveButton
import com.example.fitnesstracker.ui.components.fieldErrorText
import com.example.fitnesstracker.ui.components.validateInt
import com.example.fitnesstracker.ui.workoutName

// Bottom sheet «Записати тренування». Запис виконує WorkoutViewModel
@Composable
fun AddWorkoutSheet(
    state: WorkoutUiState,
    viewModel: WorkoutViewModel,
    onDismiss: () -> Unit
) {
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val durationError = validateInt(state.duration, Limits.Duration, required = true)

    // ViewModel очищає форму лише після запису в базу — тоді й закриваємо
    LaunchedEffect(saving, state.duration, state.errorRes) {
        if (saving && state.duration.isEmpty()) onDismiss()
        else if (state.errorRes != null) saving = false
    }

    FitSheet(title = stringResource(R.string.workout_add), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.workout_type),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            FilterChips(
                options = WorkoutType.entries.toList(),
                selected = state.type,
                label = { workoutName(it.name) },
                onSelect = viewModel::onTypeChange
            )
        }
        FitTextField(
            value = state.duration,
            onValueChange = { viewModel.onDurationChange(it.trim()) },
            label = stringResource(R.string.workout_duration),
            suffix = stringResource(R.string.unit_minutes),
            error = fieldErrorText(durationError, Limits.Duration)
                .takeIf { submitted && !saving },
            keyboardType = KeyboardType.Number,
            modifier = Modifier.fillMaxWidth()
        )
        FitTextField(
            value = state.notes,
            onValueChange = viewModel::onNotesChange,
            label = stringResource(R.string.workout_notes),
            singleLine = false,
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        state.errorRes?.let { res ->
            Text(
                text = stringResource(res),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelMedium
            )
        }
        SaveButton(
            text = stringResource(R.string.action_save),
            enabled = !saving,
            onClick = {
                submitted = true
                if (durationError == null) {
                    saving = true
                    viewModel.addWorkout()
                }
            }
        )
    }
}
