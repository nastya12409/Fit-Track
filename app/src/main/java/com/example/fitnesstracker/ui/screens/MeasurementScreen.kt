package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.MeasurementViewModel
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.fitnesstracker.data.local.Measurement
import com.example.fitnesstracker.ui.Period
import com.example.fitnesstracker.ui.changeOver
import com.example.fitnesstracker.ui.components.ConfirmDeleteDialog
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.FitFab
import com.example.fitnesstracker.ui.components.ScreenHeader
import com.example.fitnesstracker.ui.components.SegmentedControl
import com.example.fitnesstracker.ui.components.WeightChart
import com.example.fitnesstracker.ui.formatDayKey
import com.example.fitnesstracker.ui.formatMeasure
import com.example.fitnesstracker.ui.measurementsIn
import com.example.fitnesstracker.ui.theme.FitColors
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

// Менші відмінності вважаємо відсутністю змін (похибка Double)
private const val NO_CHANGE = 0.005

// Екран «Заміри»: графік ваги, обхвати та записи. Додавання — через FAB
@Composable
fun MeasurementsScreen(
    viewModel: MeasurementViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var period by rememberSaveable { mutableStateOf(Period.MONTH) }
    var entryToDelete by remember { mutableStateOf<Measurement?>(null) }

    val latest = uiState.entries.firstOrNull()
    val points = remember(uiState.entries, uiState.date, period) {
        measurementsIn(uiState.entries, uiState.date, period)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(
                overline = stringResource(R.string.measure_subtitle),
                title = stringResource(R.string.measure_title)
            )

            if (latest == null) {
                EmptyState(
                    title = stringResource(R.string.measure_empty),
                    hint = stringResource(R.string.measure_empty_hint)
                )
            } else {
                WeightCard(latest.weightKg, points, period) { period = it }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GirthCard(
                        label = R.string.measure_waist_short,
                        value = latest.waistCm,
                        change = changeOver(points) { it.waistCm },
                        period = period,
                        modifier = Modifier.weight(1f)
                    )
                    GirthCard(
                        label = R.string.measure_hips_short,
                        value = latest.hipsCm,
                        change = changeOver(points) { it.hipsCm },
                        period = period,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.measure_entries),
                        style = MaterialTheme.typography.titleLarge
                    )
                    FitCard {
                        uiState.entries.forEachIndexed { index, entry ->
                            if (index > 0) HorizontalDivider(color = FitColors.Track)
                            MeasurementRow(entry) { entryToDelete = entry }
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
            text = stringResource(R.string.measure_add),
            onClick = { showSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        )
    }

    if (showSheet) {
        AddMeasurementSheet(uiState, viewModel) { showSheet = false }
    }

    entryToDelete?.let { entry ->
        ConfirmDeleteDialog(
            itemName = formatDayKey(entry.date),
            onConfirm = {
                viewModel.deleteEntry(entry.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

@StringRes
private fun periodSuffix(period: Period): Int = when (period) {
    Period.WEEK -> R.string.measure_for_week
    Period.MONTH -> R.string.measure_for_month
    Period.YEAR -> R.string.measure_for_year
}

@Composable
private fun WeightCard(
    currentWeight: Double,
    points: List<Measurement>,
    period: Period,
    onPeriodChange: (Period) -> Unit
) {
    FitCard(shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.measure_weight_short),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = formatMeasure(currentWeight),
                            style = MaterialTheme.typography.displayLarge,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = stringResource(R.string.unit_kg),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                }
                changeOver(points) { it.weightKg }?.let { WeightBadge(it, period) }
            }

            SegmentedControl(
                options = Period.entries.toList(),
                selected = period,
                label = {
                    stringResource(
                        when (it) {
                            Period.WEEK -> R.string.period_week
                            Period.MONTH -> R.string.period_month
                            Period.YEAR -> R.string.period_year
                        }
                    )
                },
                onSelect = onPeriodChange
            )

            if (points.size < 2) {
                Text(
                    text = stringResource(R.string.measure_chart_empty),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column {
                    WeightChart(
                        values = points.map { it.weightKg },
                        description = stringResource(
                            R.string.measure_chart_description,
                            formatMeasure(points.first().weightKg),
                            formatMeasure(points.last().weightKg)
                        )
                    )
                    Row {
                        ChartDate(points.first().date, Modifier.weight(1f))
                        ChartDate(points.last().date)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartDate(key: String, modifier: Modifier = Modifier) {
    Text(
        text = formatDayKey(key),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

// Зниження ваги — зелене; приріст нейтральний, бо мети користувача ми не знаємо
@Composable
private fun WeightBadge(change: Double, period: Period) {
    val unchanged = abs(change) < NO_CHANGE
    val decreased = !unchanged && change < 0
    val color = if (decreased) FitColors.Success else MaterialTheme.colorScheme.onSurfaceVariant
    val container = if (decreased) FitColors.SuccessContainer else FitColors.SurfaceMuted
    val suffix = stringResource(periodSuffix(period))

    Row(
        modifier = Modifier
            .background(container, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (!unchanged) {
            Icon(
                painter = painterResource(
                    if (decreased) R.drawable.ic_ft_arrow_down else R.drawable.ic_ft_arrow_up
                ),
                contentDescription = stringResource(
                    if (decreased) R.string.measure_decreased else R.string.measure_increased
                ),
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = if (unchanged) {
                stringResource(R.string.measure_no_change, suffix)
            } else {
                stringResource(R.string.measure_weight_change, formatMeasure(abs(change)), suffix)
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

@Composable
private fun GirthCard(
    @StringRes label: Int,
    value: Double,
    change: Double?,
    period: Period,
    modifier: Modifier
) {
    FitCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.measure_cm_value, formatMeasure(value)),
                style = MaterialTheme.typography.headlineSmall
            )
            if (change != null) {
                val suffix = stringResource(periodSuffix(period))
                val unchanged = abs(change) < NO_CHANGE
                Text(
                    text = if (unchanged) {
                        stringResource(R.string.measure_no_change, suffix)
                    } else {
                        val sign = if (change < 0) "−" else "+"
                        stringResource(
                            R.string.measure_girth_change,
                            sign + formatMeasure(abs(change)),
                            suffix
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (!unchanged && change < 0) FitColors.Success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MeasurementRow(entry: Measurement, onDelete: () -> Unit) {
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
            Text(
                text = formatDayKey(entry.date),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = stringResource(
                    R.string.measure_line,
                    formatMeasure(entry.waistCm),
                    formatMeasure(entry.hipsCm)
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = stringResource(R.string.measure_kg_value, formatMeasure(entry.weightKg)),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
