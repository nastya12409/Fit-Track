package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.MeasurementsUiState
import com.example.fitnesstracker.ui.viewmodel.MeasurementViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.ui.components.FitSheet
import com.example.fitnesstracker.ui.components.FitTextField
import com.example.fitnesstracker.ui.components.Limits
import com.example.fitnesstracker.ui.components.SaveButton
import com.example.fitnesstracker.ui.components.decimalErrorText
import com.example.fitnesstracker.ui.components.normalizeDecimal
import com.example.fitnesstracker.ui.components.validateDecimal

// Bottom sheet «Новий замір». Запис виконує MeasurementViewModel
@Composable
fun AddMeasurementSheet(
    state: MeasurementsUiState,
    viewModel: MeasurementViewModel,
    onDismiss: () -> Unit
) {
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val weightError = validateDecimal(state.weight, Limits.Weight)
    val waistError = validateDecimal(state.waist, Limits.Waist)
    val hipsError = validateDecimal(state.hips, Limits.Hips)
    val showErrors = submitted && !saving

    // ViewModel очищає форму лише після запису в базу — тоді й закриваємо
    LaunchedEffect(saving, state.weight, state.errorRes) {
        if (saving && state.weight.isEmpty()) onDismiss()
        else if (state.errorRes != null) saving = false
    }

    FitSheet(title = stringResource(R.string.measure_add), onDismiss = onDismiss) {
        FitTextField(
            value = state.weight,
            onValueChange = { viewModel.onWeightChange(normalizeDecimal(it)) },
            label = stringResource(R.string.measure_weight),
            suffix = stringResource(R.string.unit_kg),
            error = decimalErrorText(weightError, Limits.Weight).takeIf { showErrors },
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FitTextField(
                value = state.waist,
                onValueChange = { viewModel.onWaistChange(normalizeDecimal(it)) },
                label = stringResource(R.string.measure_waist),
                suffix = stringResource(R.string.unit_cm),
                error = decimalErrorText(waistError, Limits.Waist).takeIf { showErrors },
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            FitTextField(
                value = state.hips,
                onValueChange = { viewModel.onHipsChange(normalizeDecimal(it)) },
                label = stringResource(R.string.measure_hips),
                suffix = stringResource(R.string.unit_cm),
                error = decimalErrorText(hipsError, Limits.Hips).takeIf { showErrors },
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
                modifier = Modifier.weight(1f)
            )
        }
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
                if (weightError == null && waistError == null && hipsError == null) {
                    saving = true
                    viewModel.addEntry()
                }
            }
        )
    }
}
