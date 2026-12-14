package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.WorkoutType
import com.example.fitnesstracker.ui.viewmodel.WorkoutViewModel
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.data.local.WorkoutEntry
import com.example.fitnesstracker.ui.PluralForm
import com.example.fitnesstracker.ui.components.ConfirmDeleteDialog
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FilterChips
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.FitFab
import com.example.fitnesstracker.ui.components.IconBadge
import com.example.fitnesstracker.ui.components.ScreenHeader
import com.example.fitnesstracker.ui.dayOfMonth
import com.example.fitnesstracker.ui.formatShortDayKey
import com.example.fitnesstracker.ui.formatWeekday
import com.example.fitnesstracker.ui.lastDayKeys
import com.example.fitnesstracker.ui.theme.FitColors
import com.example.fitnesstracker.ui.ukrainianPluralForm
import com.example.fitnesstracker.ui.workoutName
import com.example.fitnesstracker.ui.workoutStyle
import org.koin.androidx.compose.koinViewModel

private const val WEEK_DAYS = 7

// Екран «Тренування»: 7 днів, статистика, фільтри та історія. Додавання — через FAB
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by rememberSaveable { mutableStateOf(false) }
    // null = усі типи; зберігаємо назву enum, щоб пережити перемикання вкладок
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var entryToDelete by remember { mutableStateOf<WorkoutEntry?>(null) }

    val week = remember(uiState.date) { lastDayKeys(uiState.date, WEEK_DAYS) }
    val weekEntries = uiState.entries.filter { it.date in week }
    val visible = uiState.entries.filter { filter == null || it.type == filter }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(
                overline = stringResource(R.string.workout_last_week),
                title = stringResource(R.string.workout_title)
            )
            WeekStrip(
                days = week,
                activeDays = weekEntries.map { it.date }.toSet(),
                today = uiState.date
            )
            WeekStats(weekEntries)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.workout_history),
                    style = MaterialTheme.typography.titleLarge
                )
                FilterChips(
                    options = listOf<String?>(null) + WorkoutType.entries.map { it.name },
                    selected = filter,
                    label = { filterLabel(it) },
                    onSelect = { filter = it }
                )
                when {
                    uiState.entries.isEmpty() -> EmptyState(
                        title = stringResource(R.string.workout_empty),
                        hint = stringResource(R.string.workout_empty_hint)
                    )
                    visible.isEmpty() -> EmptyState(
                        title = stringResource(R.string.workout_filter_empty),
                        hint = stringResource(R.string.workout_filter_empty_hint)
                    )
                    else -> {
                        FitCard {
                            visible.forEachIndexed { index, entry ->
                                if (index > 0) HorizontalDivider(color = FitColors.Track)
                                WorkoutRow(entry) { entryToDelete = entry }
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
        }

        FitFab(
            text = stringResource(R.string.workout_add),
            onClick = { showSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        )
    }

    if (showSheet) {
        AddWorkoutSheet(uiState, viewModel) { showSheet = false }
    }

    entryToDelete?.let { entry ->
        ConfirmDeleteDialog(
            itemName = workoutName(entry.type),
            onConfirm = {
                viewModel.deleteWorkout(entry.id)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

// У фільтрах для домашнього тренування коротка назва з макета
@Composable
private fun filterLabel(type: String?): String = when (type) {
    null -> stringResource(R.string.filter_all)
    WorkoutType.HOME_WORKOUT.name -> stringResource(R.string.type_home_short)
    else -> workoutName(type)
}

// Сім останніх днів: галочка — було тренування, пунктир — сьогодні
@Composable
private fun WeekStrip(days: List<String>, activeDays: Set<String>, today: String) {
    FitCard(shape = MaterialTheme.shapes.extraLarge) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.forEach { day ->
                WeekDay(
                    day = day,
                    active = day in activeDays,
                    isToday = day == today,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WeekDay(day: String, active: Boolean, isToday: Boolean, modifier: Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val description = stringResource(
        if (active) R.string.workout_day_active else R.string.workout_day_rest,
        formatShortDayKey(day)
    )

    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = formatWeekday(day),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (isToday) primary else muted
        )
        val circle = when {
            active -> Modifier.background(primary, CircleShape)
            isToday -> Modifier.dashedCircle(primary)
            else -> Modifier.background(FitColors.SurfaceMuted, CircleShape)
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .then(circle),
            contentAlignment = Alignment.Center
        ) {
            if (active) {
                Icon(
                    painter = painterResource(R.drawable.ic_ft_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = dayOfMonth(day),
                    fontSize = 13.sp,
                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                    color = if (isToday) primary else muted
                )
            }
        }
    }
}

private fun Modifier.dashedCircle(color: Color): Modifier = drawBehind {
    val width = 2.dp.toPx()
    drawCircle(
        color = color,
        radius = (size.minDimension - width) / 2,
        style = Stroke(
            width = width,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
        )
    )
}

// Статистика за ті самі 7 днів
@Composable
private fun WeekStats(entries: List<WorkoutEntry>) {
    val count = entries.size
    val minutes = entries.sumOf { it.durationMinutes }
    val average = if (count == 0) 0 else minutes / count

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Stat(
            value = count.toString(),
            unit = null,
            label = stringResource(
                when (ukrainianPluralForm(count)) {
                    PluralForm.ONE -> R.string.workout_count_one
                    PluralForm.FEW -> R.string.workout_count_few
                    PluralForm.MANY -> R.string.workout_count_many
                }
            ),
            modifier = Modifier.weight(1f)
        )
        Stat(
            value = minutes.toString(),
            unit = stringResource(R.string.unit_minutes),
            label = stringResource(R.string.workout_stat_total),
            modifier = Modifier.weight(1f)
        )
        Stat(
            value = average.toString(),
            unit = stringResource(R.string.unit_minutes),
            label = stringResource(R.string.workout_stat_average),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Stat(value: String, unit: String?, label: String, modifier: Modifier) {
    FitCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline()
                )
                if (unit != null) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Рядок історії: «Тип · нотатки», дата та тривалість; довгий тап — видалення
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WorkoutRow(entry: WorkoutEntry, onDelete: () -> Unit) {
    val style = workoutStyle(entry.type)
    val name = workoutName(entry.type)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onLongClickLabel = stringResource(R.string.action_delete),
                onLongClick = onDelete,
                onClick = {}
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconBadge(
            icon = style.icon, tint = style.tint, container = style.container,
            size = 40.dp, iconSize = 20.dp, corner = 12.dp
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (entry.notes.isBlank()) name else "$name · ${entry.notes}",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = formatShortDayKey(entry.date),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = stringResource(R.string.unit_minutes_value, entry.durationMinutes),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
