package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.ArticleCategory
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.ArticleViewModel
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.example.fitnesstracker.data.local.Article
import com.example.fitnesstracker.ui.FEATURED_ARTICLE_ID
import com.example.fitnesstracker.ui.categoryName
import com.example.fitnesstracker.ui.categoryStyle
import com.example.fitnesstracker.ui.components.BackHeader
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FilterChips
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.components.IconBadge
import com.example.fitnesstracker.ui.components.SearchField
import com.example.fitnesstracker.ui.readingMinutes
import com.example.fitnesstracker.ui.theme.FitColors
import org.koin.androidx.compose.koinViewModel

// Екран «Статті»: пошук, фільтр категорій, виділена стаття та список
@Composable
fun ArticlesScreen(
    navController: NavController,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    val search = query.trim()
    val found = uiState.visibleArticles.filter {
        it.title.contains(search, ignoreCase = true) ||
            it.content.contains(search, ignoreCase = true)
    }
    // Під час пошуку виділеної статті немає — лише звичайний список
    val featured = if (search.isEmpty()) {
        found.firstOrNull { it.id == FEATURED_ARTICLE_ID } ?: found.firstOrNull()
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackHeader(
            title = stringResource(R.string.articles_heading),
            onBack = dropUnlessResumed { navController.popBackStack() }
        ) {
            FilledIconButton(
                onClick = dropUnlessResumed { navController.navigate("article_new") },
                modifier = Modifier.size(44.dp),
                shape = MaterialTheme.shapes.medium,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ft_plus),
                    contentDescription = stringResource(R.string.articles_write),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        SearchField(query, { query = it }, stringResource(R.string.articles_search))

        FilterChips(
            options = listOf<ArticleCategory?>(null) + ArticleCategory.entries,
            selected = uiState.filter,
            label = {
                if (it == null) stringResource(R.string.filter_all) else categoryName(it.name)
            },
            onSelect = viewModel::onFilterChange
        )

        if (found.isEmpty()) {
            val (title, hint) = when {
                uiState.articles.isEmpty() ->
                    R.string.articles_empty to R.string.articles_empty_hint
                search.isNotEmpty() ->
                    R.string.home_search_empty to R.string.home_search_empty_hint
                else ->
                    R.string.articles_empty_filter to R.string.articles_empty_filter_hint
            }
            EmptyState(title = stringResource(title), hint = stringResource(hint))
        } else {
            val open = { article: Article -> navController.navigate("article/${article.id}") }
            if (featured != null) FeaturedCard(featured) { open(featured) }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                found.filter { it.id != featured?.id }.forEach { article ->
                    ArticleRow(article) { open(article) }
                }
            }
        }
    }
}

@Composable
private fun FeaturedCard(article: Article, onClick: () -> Unit) {
    val style = categoryStyle(article.category)

    FitCard(shape = MaterialTheme.shapes.extraLarge, onClick = onClick) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(FitColors.FeaturedBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(style.icon),
                contentDescription = null,
                tint = FitColors.FeaturedIcon,
                modifier = Modifier.size(72.dp)
            )
            Text(
                text = stringResource(R.string.articles_featured),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.ExtraBold,
                color = FitColors.FeaturedBackground,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.article_meta,
                    categoryName(article.category),
                    readingMinutes(article.content)
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = style.tint
            )
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
private fun ArticleRow(article: Article, onClick: () -> Unit) {
    val style = categoryStyle(article.category)

    FitCard(onClick = onClick) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(
                icon = style.icon, tint = style.tint, container = style.container,
                size = 56.dp, iconSize = 24.dp, corner = 14.dp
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
                        R.string.article_meta_short,
                        categoryName(article.category),
                        readingMinutes(article.content)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
