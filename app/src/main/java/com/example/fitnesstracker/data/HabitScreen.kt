package com.example.fitnesstracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.example.fitnesstracker.ui.theme.FitMauve
import org.koin.androidx.compose.koinViewModel

// Екран «Звички»: форма + статистика + список зі щоденними відмітками
@Composable
fun HabitScreen(
    navController: NavController,
    viewModel: HabitViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        emoji = "✅",
        title = stringResource(R.string.habits_title),
        subtitle = stringResource(R.string.habits_today, uiState.date),
        accent = FitMauve,
        onBack = { navController.popBackStack() }
    ) {
        // Форма додавання звички
        AppField(
            value = uiState.newName,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.habits_add_field),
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
            text = stringResource(R.string.habits_add),
            accent = FitMauve,
            onClick = viewModel::addHabit
        )

        //  Статистика звичок
        StatsCard(accent = FitMauve, title = stringResource(R.string.habits_stats)) {
            Text(
                text = stringResource(
                    R.string.habits_stats_line,
                    uiState.doneToday,
                    uiState.habits.size,
                    uiState.marks.size
                ),
                fontSize = 14.sp
            )
        }

        //  Список звичок
        SectionTitle(stringResource(R.string.habits_heading), FitMauve)

        if (uiState.habits.isEmpty()) {
            Text(
                text = stringResource(R.string.habits_empty),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            uiState.habits.forEach { habit ->
                AppCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Назва + своя статистика звички
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = stringResource(
                                    R.string.habit_stats_line,
                                    uiState.doneCount(habit.id),
                                    uiState.streak(habit.id)
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // Щоденна відмітка: галочка «зроблено сьогодні»
                        Checkbox(
                            checked = uiState.isDoneToday(habit.id),
                            onCheckedChange = { viewModel.toggleDone(habit.id) },
                            colors = CheckboxDefaults.colors(checkedColor = FitMauve)
                        )
                        TextButton(
                            onClick = { viewModel.deleteHabit(habit.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = FitMauve)
                        ) {
                            Text(stringResource(R.string.habit_delete))
                        }
                    }
                }
            }
        }
    }
}