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
import com.example.fitnesstracker.ui.theme.FitSlate
import org.koin.androidx.compose.koinViewModel

// Екран «Заміри»: форма + прогрес проти попереднього запису + список
@Composable
fun MeasurementsScreen(
    navController: NavController,
    viewModel: MeasurementViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        emoji = "📏",
        title = stringResource(R.string.measure_title),
        subtitle = stringResource(R.string.measure_today, uiState.date),
        accent = FitSlate,
        onBack = { navController.popBackStack() }
    ) {
        // Форма додавання запису
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppField(
                value = uiState.weight,
                onValueChange = viewModel::onWeightChange,
                label = stringResource(R.string.measure_weight),
                modifier = Modifier.weight(1f)
            )
            AppField(
                value = uiState.waist,
                onValueChange = viewModel::onWaistChange,
                label = stringResource(R.string.measure_waist),
                modifier = Modifier.weight(1f)
            )
            AppField(
                value = uiState.hips,
                onValueChange = viewModel::onHipsChange,
                label = stringResource(R.string.measure_hips),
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
            text = stringResource(R.string.measure_add),
            accent = FitSlate,
            onClick = viewModel::addEntry
        )

        //  Прогрес проти попереднього запису
        StatsCard(accent = FitSlate, title = stringResource(R.string.measure_progress)) {
            val deltas = uiState.deltas
            if (deltas == null) {
                Text(
                    text = stringResource(R.string.measure_progress_first),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.measure_progress_line,
                        deltas.first,
                        deltas.second,
                        deltas.third
                    ),
                    fontSize = 14.sp
                )
            }
        }

        //  Список записів
        SectionTitle(stringResource(R.string.measure_entries), FitSlate)

        if (uiState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.measure_empty),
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
                                text = entry.date,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = stringResource(
                                    R.string.measure_line,
                                    entry.weightKg,
                                    entry.waistCm,
                                    entry.hipsCm
                                ),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { viewModel.deleteEntry(entry.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = FitSlate)
                        ) {
                            Text(stringResource(R.string.measure_delete))
                        }
                    }
                }
            }
        }
    }
}