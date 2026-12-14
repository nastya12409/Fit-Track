package com.example.fitnesstracker.ui.screens
import com.example.fitnesstracker.ArticleCategory
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.viewmodel.ArticleViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.example.fitnesstracker.ui.categoryName
import com.example.fitnesstracker.ui.components.BackHeader
import com.example.fitnesstracker.ui.components.FilterChips
import com.example.fitnesstracker.ui.components.FitTextField
import com.example.fitnesstracker.ui.components.SaveButton
import org.koin.androidx.compose.koinViewModel

// Окремий екран створення статті
@Composable
fun NewArticleScreen(
    navController: NavController,
    viewModel: ArticleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val titleMissing = uiState.title.isBlank()
    val contentMissing = uiState.content.isBlank()
    val showErrors = submitted && !saving

    // Повертаємось лише після запису: ранній вихід скасував би корутину ViewModel
    LaunchedEffect(saving, uiState.title, uiState.errorRes) {
        if (saving && uiState.title.isEmpty()) navController.popBackStack()
        else if (uiState.errorRes != null) saving = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackHeader(
            title = stringResource(R.string.articles_new),
            onBack = dropUnlessResumed { navController.popBackStack() }
        )
        FitTextField(
            value = uiState.title,
            onValueChange = viewModel::onTitleChange,
            label = stringResource(R.string.articles_title_field),
            error = if (showErrors && titleMissing) {
                stringResource(R.string.articles_error_title)
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.articles_category),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            FilterChips(
                options = ArticleCategory.entries.toList(),
                selected = uiState.category,
                label = { categoryName(it.name) },
                onSelect = viewModel::onCategoryChange
            )
        }
        FitTextField(
            value = uiState.content,
            onValueChange = viewModel::onContentChange,
            label = stringResource(R.string.articles_content_field),
            error = if (showErrors && contentMissing) {
                stringResource(R.string.articles_error_content)
            } else {
                null
            },
            singleLine = false,
            minLines = 8,
            modifier = Modifier.fillMaxWidth()
        )
        SaveButton(
            text = stringResource(R.string.articles_save),
            enabled = !saving,
            onClick = {
                submitted = true
                if (!titleMissing && !contentMissing) {
                    saving = true
                    viewModel.addArticle()
                }
            }
        )
    }
}
