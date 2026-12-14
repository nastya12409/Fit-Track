package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.ArticleViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.example.fitnesstracker.ui.categoryName
import com.example.fitnesstracker.ui.categoryStyle
import com.example.fitnesstracker.ui.components.BackHeader
import com.example.fitnesstracker.ui.components.ConfirmDeleteDialog
import com.example.fitnesstracker.ui.components.EmptyState
import com.example.fitnesstracker.ui.components.FitCard
import com.example.fitnesstracker.ui.readingMinutes
import org.koin.androidx.compose.koinViewModel

// Екран читання однієї статті
@Composable
fun ArticleDetailScreen(
    articleId: Int,
    navController: NavController,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val article = uiState.articles.firstOrNull { it.id == articleId }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    // Повертаємось, коли стаття справді зникла з бази
    LaunchedEffect(deleting, article) {
        if (deleting && article == null) navController.popBackStack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackHeader(
            title = stringResource(R.string.article_heading),
            onBack = dropUnlessResumed { navController.popBackStack() }
        )

        if (article == null) {
            // Порожній список означає, що дані ще завантажуються
            if (!deleting && uiState.articles.isNotEmpty()) {
                EmptyState(
                    title = stringResource(R.string.article_not_found),
                    hint = stringResource(R.string.article_not_found_hint)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(
                        R.string.article_meta,
                        categoryName(article.category),
                        readingMinutes(article.content)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = categoryStyle(article.category).tint
                )
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall,
                    lineHeight = 29.sp
                )
            }
            FitCard {
                Text(
                    text = article.content,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            OutlinedButton(
                onClick = { confirmDelete = true },
                enabled = !deleting,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.articles_delete))
            }
        }
    }

    if (confirmDelete && article != null) {
        ConfirmDeleteDialog(
            itemName = article.title,
            onConfirm = {
                confirmDelete = false
                deleting = true
                viewModel.deleteArticle(article.id)
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
