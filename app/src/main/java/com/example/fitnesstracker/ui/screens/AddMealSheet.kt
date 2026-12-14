package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.FoodUiState
import com.example.fitnesstracker.ui.viewmodel.FoodViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.data.local.FoodEntry
import com.example.fitnesstracker.ui.components.FitSheet
import com.example.fitnesstracker.ui.components.FitTextField
import com.example.fitnesstracker.ui.components.Limits
import com.example.fitnesstracker.ui.components.SaveButton
import com.example.fitnesstracker.ui.components.fieldErrorText
import com.example.fitnesstracker.ui.components.validateInt
import com.example.fitnesstracker.ui.theme.FitShapes

private const val RECENT_LIMIT = 3

// Bottom sheet «Додати страву». Поля й запис — у FoodViewModel, тут лише UI та перевірка
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMealSheet(
    state: FoodUiState,
    viewModel: FoodViewModel,
    onDismiss: () -> Unit
) {
    // Помилки показуємо після першої спроби зберегти
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showDetails by remember {
        mutableStateOf(state.water.isNotEmpty() || state.sugar.isNotEmpty())
    }

    val caloriesError = validateInt(state.calories, Limits.Calories, required = true)
    val proteinsError = validateInt(state.proteins, Limits.Macro)
    val fatsError = validateInt(state.fats, Limits.Macro)
    val carbsError = validateInt(state.carbs, Limits.Macro)
    val waterError = validateInt(state.water, Limits.Water)
    val sugarError = validateInt(state.sugar, Limits.Sugar)
    val nameError = if (state.name.isBlank()) R.string.food_error_name else null

    // ViewModel очищає форму лише після запису в базу — тоді й закриваємо
    LaunchedEffect(saving, state.name, state.errorRes) {
        if (saving && state.name.isEmpty()) onDismiss()
        else if (state.errorRes != null) saving = false
    }

    fun save() {
        submitted = true
        val detailsInvalid = waterError != null || sugarError != null
        if (detailsInvalid) showDetails = true
        val valid = nameError == null && caloriesError == null && proteinsError == null &&
            fatsError == null && carbsError == null && !detailsInvalid
        if (valid) {
            saving = true
            viewModel.addEntry()
        }
    }

    FitSheet(title = stringResource(R.string.food_sheet_title), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FitTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.food_name),
                error = nameError?.takeIf { submitted && !saving }?.let { stringResource(it) },
                modifier = Modifier.fillMaxWidth()
            )
            val recent = recentMeals(state.entries)
            if (recent.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recent.forEach { meal ->
                        RecentMealChip(meal.name) {
                            viewModel.onNameChange(meal.name)
                            viewModel.onCaloriesChange(meal.calories.toString())
                            viewModel.onProteinsChange(meal.proteins.toString())
                            viewModel.onFatsChange(meal.fats.toString())
                            viewModel.onCarbsChange(meal.carbs.toString())
                        }
                    }
                }
            }
        }

        NumberField(
            value = state.calories,
            onValueChange = viewModel::onCaloriesChange,
            label = stringResource(R.string.food_calories_label),
            suffix = stringResource(R.string.unit_kcal),
            error = fieldErrorText(caloriesError, Limits.Calories).takeIf { submitted && !saving },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val grams = stringResource(R.string.unit_g)
            NumberField(
                value = state.proteins,
                onValueChange = viewModel::onProteinsChange,
                label = stringResource(R.string.macro_proteins),
                suffix = grams,
                error = fieldErrorText(proteinsError, Limits.Macro).takeIf { submitted },
                modifier = Modifier.weight(1f)
            )
            NumberField(
                value = state.fats,
                onValueChange = viewModel::onFatsChange,
                label = stringResource(R.string.macro_fats),
                suffix = grams,
                error = fieldErrorText(fatsError, Limits.Macro).takeIf { submitted },
                modifier = Modifier.weight(1f)
            )
            NumberField(
                value = state.carbs,
                onValueChange = viewModel::onCarbsChange,
                label = stringResource(R.string.macro_carbs),
                suffix = grams,
                error = fieldErrorText(carbsError, Limits.Macro).takeIf { submitted },
                modifier = Modifier.weight(1f)
            )
        }

        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { showDetails = !showDetails }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.food_details),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(R.drawable.ic_ft_chevron_down),
                    contentDescription = stringResource(
                        if (showDetails) R.string.action_collapse else R.string.action_expand
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (showDetails) 180f else 0f)
                )
            }
            if (showDetails) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberField(
                        value = state.water,
                        onValueChange = viewModel::onWaterChange,
                        label = stringResource(R.string.home_water),
                        suffix = stringResource(R.string.unit_ml),
                        error = fieldErrorText(waterError, Limits.Water).takeIf { submitted },
                        modifier = Modifier.weight(1f)
                    )
                    NumberField(
                        value = state.sugar,
                        onValueChange = viewModel::onSugarChange,
                        label = stringResource(R.string.food_sugar_label),
                        suffix = stringResource(R.string.unit_g),
                        error = fieldErrorText(sugarError, Limits.Sugar).takeIf { submitted },
                        imeAction = ImeAction.Done,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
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
            onClick = ::save
        )
    }
}

// Поле для цілих чисел: цифрова клавіатура, зайві пробіли відкидаються
@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String,
    error: String?,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next
) {
    FitTextField(
        value = value,
        onValueChange = { onValueChange(it.trim()) },
        label = label,
        suffix = suffix,
        error = error,
        keyboardType = KeyboardType.Number,
        imeAction = imeAction,
        modifier = modifier
    )
}

@Composable
private fun RecentMealChip(name: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = FitShapes.Chip,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

// Останні унікальні страви вибраного дня (без записів лише про воду)
private fun recentMeals(entries: List<FoodEntry>): List<FoodEntry> =
    entries.asReversed()
        .filterNot { it.isWaterOnly }
        .distinctBy { it.name }
        .take(RECENT_LIMIT)

// Запис, у якому є тільки вода
internal val FoodEntry.isWaterOnly: Boolean
    get() = water > 0 && calories == 0 && proteins == 0 && fats == 0 &&
        carbs == 0 && sugar == 0
