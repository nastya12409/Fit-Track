package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.openTab
import com.example.fitnesstracker.ui.viewmodel.FoodUiState
import com.example.fitnesstracker.ui.viewmodel.WorkoutViewModel
import com.example.fitnesstracker.ui.viewmodel.HabitViewModel
import com.example.fitnesstracker.ui.viewmodel.FoodViewModel
import com.example.fitnesstracker.ui.viewmodel.ArticleViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.fitnesstracker.data.local.Article
import com.example.fitnesstracker.ui.FEATURED_ARTICLE_ID
import com.example.fitnesstracker.ui.Tab
import com.example.fitnesstracker.ui.categoryName
import com.example.fitnesstracker.ui.categoryStyle
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.IconBadge
import com.example.fitnesstracker.ui.components.StatTile
import com.example.fitnesstracker.ui.formatLiters
import com.example.fitnesstracker.ui.formatLongDate
import com.example.fitnesstracker.ui.formatNumber
import com.example.fitnesstracker.ui.readingMinutes
import com.example.fitnesstracker.ui.theme.FitColors
import org.koin.androidx.compose.koinViewModel

// Головний екран: зведення дня та стаття
@Composable
fun HomeScreen(
    navController: NavController,
    foodViewModel: FoodViewModel = koinViewModel(),
    workoutViewModel: WorkoutViewModel = koinViewModel(),
    habitViewModel: HabitViewModel = koinViewModel(),
    articleViewModel: ArticleViewModel = koinViewModel()
) {
    val food by foodViewModel.uiState.collectAsStateWithLifecycle()
    val workouts by workoutViewModel.uiState.collectAsStateWithLifecycle()
    val habits by habitViewModel.uiState.collectAsStateWithLifecycle()
    val articles by articleViewModel.uiState.collectAsStateWithLifecycle()

    val todayMinutes = workouts.entries
        .filter { it.date == workouts.date }
        .sumOf { it.durationMinutes }
    val featured = articles.articles.firstOrNull { it.id == FEATURED_ARTICLE_ID }
        ?: articles.articles.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = formatLongDate(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.home_today),
                style = MaterialTheme.typography.headlineLarge
            )
        }

        NutritionSummary(food) { navController.openTab(Tab.FOOD) }

        // Підсумки дня
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                icon = R.drawable.ic_ft_drop,
                tint = FitColors.Water,
                container = FitColors.WaterContainer,
                value = if (food.totalWater < 1000) {
                    stringResource(R.string.unit_ml_value, food.totalWater)
                } else {
                    stringResource(R.string.unit_liters_value, formatLiters(food.totalWater))
                },
                label = stringResource(R.string.home_water),
                onClick = { navController.openTab(Tab.FOOD) },
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = R.drawable.ic_ft_dumbbell,
                tint = FitColors.Primary,
                container = FitColors.PrimaryContainer,
                value = stringResource(R.string.unit_minutes_value, todayMinutes),
                label = stringResource(R.string.workout_title),
                onClick = { navController.openTab(Tab.WORKOUTS) },
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = R.drawable.ic_ft_check_circle,
                tint = FitColors.Success,
                container = FitColors.SuccessContainer,
                value = if (habits.habits.isEmpty()) {
                    stringResource(R.string.home_no_value)
                } else {
                    stringResource(R.string.home_habits_value, habits.doneToday, habits.habits.size)
                },
                label = stringResource(R.string.habits_title),
                onClick = { navController.openTab(Tab.HABITS) },
                modifier = Modifier.weight(1f)
            )
        }

        // Корисне читання
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.home_reading),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { navController.navigate("articles") }) {
                    Text(stringResource(R.string.home_all_articles))
                }
            }
            if (featured == null) {
                EmptyState(
                    title = stringResource(R.string.home_no_articles),
                    hint = stringResource(R.string.home_no_articles_hint)
                )
            } else {
                FeaturedArticleRow(featured) { navController.navigate("article/${featured.id}") }
            }
        }
    }
}

// Спожите за сьогодні: калорії та БЖВ
@Composable
private fun NutritionSummary(food: FoodUiState, onClick: () -> Unit) {
    FitCard(shape = MaterialTheme.shapes.extraLarge, onClick = onClick) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.home_calories_today),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = formatNumber(food.totalCalories),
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
            if (food.entries.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_no_food),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MacroValue(
                        stringResource(R.string.macro_proteins), food.totalProteins,
                        FitColors.Primary, Modifier.weight(1f)
                    )
                    MacroValue(
                        stringResource(R.string.macro_fats), food.totalFats,
                        FitColors.Fat, Modifier.weight(1f)
                    )
                    MacroValue(
                        stringResource(R.string.macro_carbs), food.totalCarbs,
                        FitColors.Carbs, Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroValue(label: String, grams: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = stringResource(R.string.unit_grams_value, grams),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun FeaturedArticleRow(article: Article, onClick: () -> Unit) {
    val style = categoryStyle(article.category)
    FitCard(onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IconBadge(
                icon = style.icon, tint = style.tint, container = style.container,
                size = 48.dp, iconSize = 22.dp, corner = 14.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    lineHeight = 20.sp
                )
                Text(
                    text = stringResource(
                        R.string.article_meta,
                        categoryName(article.category),
                        readingMinutes(article.content)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ChevronRight()
        }
    }
}

@Composable
private fun ChevronRight() {
    Icon(
        painter = painterResource(R.drawable.ic_ft_chevron_right),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
    )
}
