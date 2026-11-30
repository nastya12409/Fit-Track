package com.example.fitnesstracker
import android.os.Bundle
import androidx.compose.ui.graphics.Brush
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.fitnesstracker.ui.theme.FitBlue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitnesstracker.ui.theme.MyApplicationTheme
import com.example.fitnesstracker.ui.theme.darkened
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    //навігація: два маршрути
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "list"
                    ) {
                        composable("list") {
                            HomeScreen(navController = navController)
                        }

                        composable("food") {
                            FoodScreen(navController = navController)
                        }
                        // маршрут екрана матеріалів про спорт
                        composable("articles") {
                            ArticlesScreen(navController = navController)
                        }
                        // маршрут екрана замірів
                        composable("measurements") {
                            MeasurementsScreen(navController = navController)
                        }
                        // маршрут екрана тренувань
                        composable("workouts") {
                            WorkoutScreen(navController = navController)
                        }
                        // маршрут екрана звичок
                        composable("habits") {
                            HabitScreen(navController = navController)
                        }
                        // екран читання однієї статті (id з URL)
                        composable("article/{articleId}") { backStackEntry ->
                            val articleId =
                                backStackEntry.arguments?.getString("articleId")?.toInt() ?: 1
                            ArticleDetailScreen(articleId = articleId, navController = navController)
                        }
                        // другий екран з аргументом itemId
                        composable("details/{itemId}") { backStackEntry ->
                            val itemId =
                                backStackEntry.arguments?.getString("itemId")?.toInt() ?: 1
                            DetailScreen(itemId = itemId, navController = navController)
                        }
                    }
                }
            }
        }
    }
}

//головний екран: назва і меню з п'яти розділів
//головний екран: градієнтна шапка + пошук + меню з п'яти розділів
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(FitBlue.darkened(0.8f), FitBlue)
                    ),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(top = 52.dp, bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "💪",
                fontSize = 110.sp,
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.align(Alignment.CenterEnd)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.screen_title),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Пошук: заокруглений, у фокусі підсвічується фірмовим кольором
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                label = { Text(stringResource(R.string.search_section)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Прапорець завантаження - тільки якщо кешу ще немає
            if (uiState.isLoading && uiState.sections.isEmpty()) {
                Text(
                    text = stringResource(R.string.loading),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Банер: немає мережі — кешований список поруч із попередженням
            if (uiState.syncError) {
                Text(
                    text = stringResource(R.string.no_connection),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                )
            }

            // Список розділів із кешу Room — видно одразу, навіть поки оновлення триває
            uiState.sections
                .filter { it.title.contains(uiState.searchQuery, ignoreCase = true) }
                .forEach { section ->
                    MenuCard(
                        emoji = section.emoji,
                        title = section.title,
                        description = section.shortDescription,
                        containerColor = section.containerColor,
                        onClick = {
                            when (section.id) {
                                1 -> navController.navigate("food")
                                2 -> navController.navigate("workouts")
                                3 -> navController.navigate("habits")
                                4 -> navController.navigate("measurements")
                                5 -> navController.navigate("articles")
                                else -> navController.navigate("details/${section.id}")
                            }
                        },
                    )
                }
        }
    }
}
// другий екран: деталі обраного розділу
@Composable
fun DetailScreen(
    itemId: Int,
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel()    // той самий екран отримує
) {
    // Підписка на стан
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Шукаємо потрібний розділ за id
    val section = uiState.sections.firstOrNull { it.id == itemId }
    if (section == null) {
        // Якщо не знайшли — показуємо повідомлення
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.section_not_found), fontSize = 18.sp)
            Button(onClick = { navController.popBackStack() }) {
                Text(stringResource(R.string.back))
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Кнопка «Назад» у topBar
            Button(onClick = { navController.popBackStack() }) {
                Text(stringResource(R.string.back))
            }
            //заголовок
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(text = section.emoji, fontSize = 40.sp)
                Text(
                    text = section.title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            //повний опис
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = section.containerColor
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = section.fullDescription,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            //список функцій розділу
            Text(
                text = stringResource(R.string.what_available),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            section.features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "•", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = feature,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MenuCard(
    emoji: String,
    title: String,
    description: String,
    containerColor: Color,
    onClick: () -> Unit
) {
    // Підбір кольору тексту під яскравість картки
    val isLight = containerColor.luminance() > 0.5f
    val textColor =
        if (isLight) Color.Black.copy(alpha = 0.87f)
        else Color.White.copy(alpha = 0.95f)
    // Напівпрозоре тло під емодзі та стрілку
    val tileColor =
        if (isLight) Color.Black.copy(alpha = 0.08f)
        else Color.White.copy(alpha = 0.18f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp)) // м'яка тінь
            // Градієнт: темніший ліворуч - основний колір праворуч
            .background(
                brush = Brush.horizontalGradient(
                    listOf(containerColor.darkened(0.82f), containerColor)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Плитка з емодзі
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(tileColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 26.sp)
            }

            Column(
                modifier = Modifier
                    .padding(start = 14.dp)
                    .weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = textColor.copy(alpha = 0.85f)
                )
            }

            // Кружечок зі стрілкою
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(tileColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "›",
                    fontSize = 24.sp,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }
    }
}

