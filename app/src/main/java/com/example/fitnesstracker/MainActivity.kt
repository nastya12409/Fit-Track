package com.example.fitnesstracker

import com.example.fitnesstracker.ui.screens.MeasurementsScreen
import com.example.fitnesstracker.ui.screens.NewArticleScreen
import com.example.fitnesstracker.ui.screens.HomeScreen
import com.example.fitnesstracker.ui.screens.ArticleDetailScreen
import com.example.fitnesstracker.ui.screens.WorkoutScreen
import com.example.fitnesstracker.ui.screens.HabitScreen
import com.example.fitnesstracker.ui.screens.FoodScreen
import com.example.fitnesstracker.ui.screens.ArticlesScreen
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fitnesstracker.ui.FitNavigationBar
import com.example.fitnesstracker.ui.Tab
import com.example.fitnesstracker.ui.theme.FitTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Тема лише світла, тому іконки системних панелей завжди темні
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            FitTrackTheme {
                FitTrackRoot()
            }
        }
    }
}

// Каркас застосунку: нижня навігація + граф екранів
@Composable
private fun FitTrackRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Статті відкриваються з Головної, тому для них активна вона
    val selectedTab = Tab.entries.firstOrNull { it.route == backStackEntry?.destination?.route }
        ?: Tab.HOME

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            FitNavigationBar(selected = selectedTab) { navController.openTab(it) }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Tab.HOME.route,
            // Системні відступи враховуються один раз тут
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Tab.HOME.route) {
                HomeScreen(navController = navController)
            }
            composable(Tab.FOOD.route) {
                FoodScreen()
            }
            composable(Tab.WORKOUTS.route) {
                WorkoutScreen()
            }
            composable(Tab.HABITS.route) {
                HabitScreen()
            }
            composable(Tab.MEASURE.route) {
                MeasurementsScreen()
            }
            // матеріали про спорт: відкриваються з Головної
            composable("articles") {
                ArticlesScreen(navController = navController)
            }
            // створення статті
            composable("article_new") {
                NewArticleScreen(navController = navController)
            }
            // екран читання однієї статті (id з URL)
            composable("article/{articleId}") { entry ->
                val articleId = entry.arguments?.getString("articleId")?.toInt() ?: 1
                ArticleDetailScreen(articleId = articleId, navController = navController)
            }
        }
    }
}

// Перехід між вкладками зі збереженням стану кожної
fun NavController.openTab(tab: Tab) {
    // «Головна» завжди веде на свій перший екран, навіть із відкритих статей
    if (tab == Tab.HOME) {
        popBackStack(Tab.HOME.route, inclusive = false, saveState = true)
        return
    }
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
