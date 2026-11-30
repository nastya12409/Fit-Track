package com.example.fitnesstracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.example.fitnesstracker.ui.theme.FitBlue
import org.koin.androidx.compose.koinViewModel

// Екран «Щоденник харчування»: форма + ітого за день + список записів
@Composable
fun FoodScreen(
    navController: NavController,
    viewModel: FoodViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        emoji = "🍽",
        title = stringResource(R.string.food_title),
        subtitle = stringResource(R.string.food_today, uiState.date),
        accent = FitBlue,
        onBack = { navController.popBackStack() }
    ) {
        //  Форма додавання запису
        AppField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.food_name),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppField(
                value = uiState.calories,
                onValueChange = viewModel::onCaloriesChange,
                label = stringResource(R.string.food_calories),
                modifier = Modifier.weight(1f)
            )
            AppField(
                value = uiState.proteins,
                onValueChange = viewModel::onProteinsChange,
                label = stringResource(R.string.food_proteins),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppField(
                value = uiState.fats,
                onValueChange = viewModel::onFatsChange,
                label = stringResource(R.string.food_fats),
                modifier = Modifier.weight(1f)
            )
            AppField(
                value = uiState.carbs,
                onValueChange = viewModel::onCarbsChange,
                label = stringResource(R.string.food_carbs),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppField(
                value = uiState.water,
                onValueChange = viewModel::onWaterChange,
                label = stringResource(R.string.food_water),
                modifier = Modifier.weight(1f)
            )
            AppField(
                value = uiState.sugar,
                onValueChange = viewModel::onSugarChange,
                label = stringResource(R.string.food_sugar),
                modifier = Modifier.weight(1f)
            )
        }

        // Повідомлення про помилку валідації
        uiState.errorRes?.let { res ->
            Text(
                text = stringResource(res),
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        AccentButton(
            text = stringResource(R.string.food_add),
            accent = FitBlue,
            onClick = viewModel::addEntry
        )

        // Ітого за день
        StatsCard(accent = FitBlue, title = stringResource(R.string.food_total)) {
            Text(
                text = stringResource(
                    R.string.food_line,
                    uiState.totalCalories,
                    uiState.totalProteins,
                    uiState.totalFats,
                    uiState.totalCarbs,
                    uiState.totalWater,
                    uiState.totalSugar
                ),
                fontSize = 14.sp
            )
        }

        //  Список записів
        SectionTitle(stringResource(R.string.food_entries), FitBlue)

        if (uiState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.food_empty),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            uiState.entries.forEach { entry ->
                AppCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = stringResource(
                                    R.string.food_line,
                                    entry.calories,
                                    entry.proteins,
                                    entry.fats,
                                    entry.carbs,
                                    entry.water,
                                    entry.sugar
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { viewModel.deleteEntry(entry.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = FitBlue)
                        ) {
                            Text(stringResource(R.string.food_delete))
                        }
                    }
                }
            }
        }
    }
}