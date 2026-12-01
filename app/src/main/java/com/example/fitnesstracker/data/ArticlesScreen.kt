package com.example.fitnesstracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

// Назва категорії статті з ресурсів (рядки — у strings.xml, правило рев'юера)
@Composable
private fun categoryLabel(category: String): String = when (category) {
    ArticleCategory.TRAINING.name -> stringResource(R.string.cat_training)
    ArticleCategory.NUTRITION.name -> stringResource(R.string.cat_nutrition)
    ArticleCategory.RECOVERY.name -> stringResource(R.string.cat_recovery)
    else -> category
}

// Екран «Матеріали про спорт»: фільтр категорій + форма + список статей
@Composable
fun ArticlesScreen(
    navController: NavController,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        emoji = "📖",
        title = stringResource(R.string.articles_title),
        subtitle = stringResource(R.string.articles_subtitle),
        accent = FitBlue,
        onBack = { navController.popBackStack() }
    ) {
        // Фільтр за категоріями: «Усі» + 3 категорії
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            FilterChip(
                selected = uiState.filter == null,
                onClick = { viewModel.onFilterChange(null) },
                label = { Text(stringResource(R.string.articles_filter_all)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = FitBlue.copy(alpha = 0.15f),
                    selectedLabelColor = FitBlue
                )
            )
            ArticleCategory.entries.forEach { category ->
                FilterChip(
                    selected = uiState.filter == category,
                    onClick = { viewModel.onFilterChange(category) },
                    label = { Text(categoryLabel(category.name)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FitBlue.copy(alpha = 0.15f),
                        selectedLabelColor = FitBlue
                    )
                )
            }
        }

        //  Форма додавання статті
        AppField(
            value = uiState.title,
            onValueChange = viewModel::onTitleChange,
            label = stringResource(R.string.articles_title_field),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.articles_category),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            ArticleCategory.entries.forEach { category ->
                FilterChip(
                    selected = uiState.category == category,
                    onClick = { viewModel.onCategoryChange(category) },
                    label = { Text(categoryLabel(category.name)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FitBlue.copy(alpha = 0.15f),
                        selectedLabelColor = FitBlue
                    )
                )
            }
        }
        AppField(
            value = uiState.content,
            onValueChange = viewModel::onContentChange,
            label = stringResource(R.string.articles_content_field),
            singleLine = false,
            minLines = 4,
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
            text = stringResource(R.string.articles_save),
            accent = FitBlue,
            onClick = viewModel::addArticle
        )

        //  Список статей
        SectionTitle(stringResource(R.string.articles_heading), FitBlue)

        if (uiState.visibleArticles.isEmpty()) {
            Text(
                text = stringResource(
                    if (uiState.filter == null) R.string.articles_empty
                    else R.string.articles_empty_filter
                ),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            uiState.visibleArticles.forEach { article ->
                AppCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("article/${article.id}") }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = article.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = categoryLabel(article.category),
                                fontSize = 12.sp,
                                color = FitBlue
                            )
                        }
                        Text(
                            text = "›",
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// Екран читання однієї статті
@Composable
fun ArticleDetailScreen(
    articleId: Int,
    navController: NavController,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Шукаємо статтю за id у списку
    val article = uiState.articles.firstOrNull { it.id == articleId }

    if (article == null) {
        // Якщо не знайшли — показуємо повідомлення
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.article_not_found), fontSize = 18.sp)
            Button(onClick = { navController.popBackStack() }) {
                Text(stringResource(R.string.back))
            }
        }
    } else {
        ScreenScaffold(
            emoji = "📖",
            title = article.title,
            subtitle = categoryLabel(article.category),
            accent = FitBlue,
            onBack = { navController.popBackStack() }
        ) {
            // Повний текст статті
            AppCard {
                Text(
                    text = article.content,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Видалення статті
            Button(
                onClick = {
                    viewModel.deleteArticle(article.id)
                    navController.popBackStack() // повертаємось до списку
                },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.articles_delete))
            }
        }
    }
}