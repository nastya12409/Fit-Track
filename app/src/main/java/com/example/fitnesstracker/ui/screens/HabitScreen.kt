package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.HabitViewModel
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnesstracker.data.local.Habit
import com.example.fitnesstracker.ui.components.ConfirmDeleteDialog
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.ScreenHeader
import com.example.fitnesstracker.ui.formatLongDate
import com.example.fitnesstracker.ui.lastDayKeys
import com.example.fitnesstracker.ui.theme.FitColors
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

private const val WEEK_DAYS = 7

// Екран «Звички»: прогрес за сьогодні та відмітка одним тапом
@Composable
fun HabitScreen(
    viewModel: HabitViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }
    val week = remember(uiState.date) { lastDayKeys(uiState.date, WEEK_DAYS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            overline = formatLongDate(),
            title = stringResource(R.string.habits_title)
        )

        if (uiState.habits.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.habits_empty),
                hint = stringResource(R.string.habits_empty_hint)
            )
        } else {
            DayProgress(done = uiState.doneToday, total = uiState.habits.size)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.habits.forEach { habit ->
                    val markedDays = uiState.marks
                        .filter { it.habitId == habit.id }
                        .map { it.date }
                        .toSet()
                    HabitRow(
                        name = habit.name,
                        done = uiState.isDoneToday(habit.id),
                        week = week.map { it in markedDays },
                        streak = uiState.streak(habit.id),
                        onToggle = { viewModel.toggleDone(habit.id) },
                        onDelete = { habitToDelete = habit }
                    )
                }
            }
            Text(
                text = stringResource(R.string.habits_delete_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        NewHabitButton { showSheet = true }
    }

    if (showSheet) {
        AddHabitSheet(uiState, viewModel) { showSheet = false }
    }

    habitToDelete?.let { habit ->
        ConfirmDeleteDialog(
            itemName = habit.name,
            onConfirm = {
                viewModel.deleteHabit(habit.id)
                habitToDelete = null
            },
            onDismiss = { habitToDelete = null }
        )
    }
}

@Composable
private fun DayProgress(done: Int, total: Int) {
    val fraction = done.toFloat() / total

    FitCard(shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row {
                Text(
                    text = stringResource(R.string.habits_progress, done, total),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.percent_value, (fraction * 100).roundToInt()),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.Success
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                color = FitColors.Success,
                trackColor = FitColors.Track,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Text(
                text = stringResource(R.string.habits_hint),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Кнопка-відмітка, назва, тиждень крапками та серія; довгий тап по рядку — видалення
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitRow(
    name: String,
    done: Boolean,
    week: List<Boolean>,
    streak: Int,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    FitCard {
        Row(
            modifier = Modifier
                .combinedClickable(
                    onLongClickLabel = stringResource(R.string.action_delete),
                    onLongClick = onDelete,
                    onClick = {}
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CheckButton(name, done, onToggle)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = name, style = MaterialTheme.typography.titleSmall)
                WeekDots(week)
            }
            if (streak > 0) StreakBadge(streak)
        }
    }
}

@Composable
private fun CheckButton(name: String, done: Boolean, onToggle: () -> Unit) {
    val description = stringResource(
        if (done) R.string.habit_uncheck else R.string.habit_check,
        name
    )
    val shape = RoundedCornerShape(14.dp)
    val look = if (done) {
        Modifier.background(FitColors.Success, shape)
    } else {
        Modifier.border(2.dp, FitColors.OutlineStrong, shape)
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .toggleable(value = done, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = description }
            .then(look),
        contentAlignment = Alignment.Center
    ) {
        if (done) {
            Icon(
                painter = painterResource(R.drawable.ic_ft_check),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// Сім крапок: останній елемент — сьогодні
@Composable
private fun WeekDots(week: List<Boolean>) {
    val description = stringResource(R.string.habit_week_description, week.count { it }, week.size)

    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        week.forEachIndexed { index, marked ->
            val color = when {
                marked -> FitColors.Success
                index == week.lastIndex -> FitColors.OutlineStrong
                else -> FitColors.Outline
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
        }
        Text(
            text = stringResource(R.string.habit_week),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun StreakBadge(days: Int) {
    Row(
        modifier = Modifier
            .background(FitColors.FatContainer, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ft_flame),
            contentDescription = stringResource(R.string.habit_streak),
            tint = FitColors.Fat,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = stringResource(R.string.habit_streak_days, days),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = FitColors.Fat
        )
    }
}

// Пунктирна кнопка під списком
@Composable
private fun NewHabitButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawRoundRect(
                    color = FitColors.OutlineStrong,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(
                        width = stroke,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                        )
                    )
                )
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ft_plus),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(R.string.habits_new),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
