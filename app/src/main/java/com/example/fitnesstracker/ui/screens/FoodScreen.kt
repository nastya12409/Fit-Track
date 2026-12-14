package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.FoodUiState
import com.example.fitnesstracker.ui.viewmodel.WATER_PORTION_ML
import com.example.fitnesstracker.ui.viewmodel.FoodViewModel
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.data.local.FoodEntry
import com.example.fitnesstracker.ui.components.ConfirmDeleteDialog
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.FitFab
import com.example.fitnesstracker.ui.components.IconBadge
import com.example.fitnesstracker.ui.formatDayKey
import com.example.fitnesstracker.ui.formatLiters
import com.example.fitnesstracker.ui.formatNumber
import com.example.fitnesstracker.ui.theme.FitColors
import org.koin.androidx.compose.koinViewModel

// Екран «Харчування»: підсумок дня, вода та список страв. Додавання — через FAB
@Composable
fun FoodScreen(
    viewModel: FoodViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<FoodEntry?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // знизу запас, щоб FAB не закривав останній запис
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FoodHeader(uiState, viewModel::previousDay, viewModel::nextDay)
            DayTotals(uiState)

            val waterName = stringResource(R.string.home_water)
            WaterCard(uiState.totalWater) { viewModel.addWater(waterName) }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.food_entries),
                    style = MaterialTheme.typography.titleMedium
                )
                if (uiState.entries.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.food_empty),
                        hint = stringResource(R.string.food_empty_hint)
                    )
                } else {
                    FitCard {
                        uiState.entries.forEachIndexed { index, entry ->
                            if (index > 0) HorizontalDivider(color = FitColors.Track)
                            FoodRow(entry) { entryToDelete = entry }
                        }
                    }
                    Text(
                        text = stringResource(R.string.delete_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        FitFab(
            text = stringResource(R.string.food_sheet_title),
            onClick = { showSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        )
    }

    if (showSheet) {
        AddMealSheet(uiState, viewModel) { showSheet = false }
    }

    entryToDelete?.let { entry ->
        ConfirmDeleteDialog(
            itemName = entry.name,
            onConfirm = {
                viewModel.deleteEntry(entry.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

// Заголовок і перемикач дня
@Composable
private fun FoodHeader(state: FoodUiState, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.nav_food),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        DayArrow(
            icon = R.drawable.ic_ft_chevron_left,
            description = R.string.food_previous_day,
            enabled = true,
            onClick = onPrevious
        )
        Text(
            text = when {
                state.isToday -> stringResource(R.string.home_today)
                state.isYesterday -> stringResource(R.string.food_yesterday)
                else -> formatDayKey(state.date)
            },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        DayArrow(
            icon = R.drawable.ic_ft_chevron_right,
            description = R.string.food_next_day,
            enabled = !state.isToday,
            onClick = onNext
        )
    }
}

@Composable
private fun DayArrow(icon: Int, description: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(44.dp),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContentColor = FitColors.OutlineStrong
        )
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DayTotals(state: FoodUiState) {
    FitCard(shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.food_total),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = formatNumber(state.totalCalories),
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        text = stringResource(R.string.unit_kcal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Total(R.string.macro_proteins, state.totalProteins, Modifier.weight(1f))
                Total(R.string.macro_fats, state.totalFats, Modifier.weight(1f))
                Total(R.string.macro_carbs, state.totalCarbs, Modifier.weight(1f))
                Total(R.string.food_sugar_label, state.totalSugar, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Total(label: Int, grams: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = stringResource(R.string.unit_grams_value, grams),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun WaterCard(totalMl: Int, onAdd: () -> Unit) {
    FitCard {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(
                icon = R.drawable.ic_ft_drop,
                tint = FitColors.Water,
                container = FitColors.WaterContainer,
                size = 36.dp, iconSize = 20.dp, corner = 12.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_water),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = stringResource(R.string.unit_liters_value, formatLiters(totalMl)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onAdd,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitColors.WaterContainer,
                    contentColor = FitColors.Water
                ),
                modifier = Modifier.height(44.dp)
            ) {
                Text(
                    text = stringResource(R.string.food_add_water, WATER_PORTION_ML),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// Рядок страви; довгий тап відкриває видалення
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FoodRow(entry: FoodEntry, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onLongClickLabel = stringResource(R.string.action_delete),
                onLongClick = onDelete,
                onClick = {}
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = entry.name, style = MaterialTheme.typography.labelLarge)
            if (!entry.isWaterOnly) {
                val parts = buildList {
                    add(
                        stringResource(
                            R.string.food_row_macros,
                            entry.proteins, entry.fats, entry.carbs
                        )
                    )
                    if (entry.water > 0) {
                        add(stringResource(R.string.food_row_water, entry.water))
                    }
                    if (entry.sugar > 0) {
                        add(stringResource(R.string.food_row_sugar, entry.sugar))
                    }
                }
                Text(
                    text = parts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = if (entry.isWaterOnly) {
                stringResource(R.string.unit_ml_value, entry.water)
            } else {
                stringResource(R.string.food_row_kcal, entry.calories)
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
}
