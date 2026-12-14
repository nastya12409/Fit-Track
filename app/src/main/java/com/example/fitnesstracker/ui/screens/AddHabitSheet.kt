package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.HabitsUiState
import com.example.fitnesstracker.ui.viewmodel.HabitViewModel
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.fitnesstracker.ui.components.FitSheet
import com.example.fitnesstracker.ui.components.FitTextField
import com.example.fitnesstracker.ui.components.SaveButton

// Bottom sheet «Нова звичка». Запис виконує HabitViewModel
@Composable
fun AddHabitSheet(
    state: HabitsUiState,
    viewModel: HabitViewModel,
    onDismiss: () -> Unit
) {
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val nameMissing = state.newName.isBlank()

    // ViewModel очищає поле лише після запису в базу — тоді й закриваємо
    LaunchedEffect(saving, state.newName, state.errorRes) {
        if (saving && state.newName.isEmpty()) onDismiss()
        else if (state.errorRes != null) saving = false
    }

    FitSheet(title = stringResource(R.string.habits_new), onDismiss = onDismiss) {
        FitTextField(
            value = state.newName,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.habits_add_field),
            error = if (submitted && !saving && nameMissing) {
                stringResource(R.string.habits_error_name)
            } else {
                null
            },
            imeAction = ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
        )
        SaveButton(
            text = stringResource(R.string.action_save),
            enabled = !saving,
            onClick = {
                submitted = true
                if (!nameMissing) {
                    saving = true
                    viewModel.addHabit()
                }
            }
        )
    }
}
