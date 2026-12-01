package com.example.fitnesstracker.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.fitnesstracker.ArticleCategory
import com.example.fitnesstracker.R
import com.example.fitnesstracker.ui.theme.FitColors

// Рекомендуємо статтю про сон, а якщо її немає — першу зі списку
const val FEATURED_ARTICLE_ID = 6

// Іконка та кольори категорії статті
data class CategoryStyle(
    @DrawableRes val icon: Int,
    val tint: Color,
    val container: Color
)

fun categoryStyle(category: String): CategoryStyle = when (category) {
    ArticleCategory.NUTRITION.name ->
        CategoryStyle(R.drawable.ic_ft_drop, FitColors.Water, FitColors.WaterContainer)
    ArticleCategory.RECOVERY.name ->
        CategoryStyle(R.drawable.ic_ft_moon, FitColors.Recovery, FitColors.RecoveryContainer)
    else ->
        CategoryStyle(R.drawable.ic_ft_dumbbell, FitColors.Primary, FitColors.PrimaryContainer)
}

@Composable
fun categoryName(category: String): String = when (category) {
    ArticleCategory.TRAINING.name -> stringResource(R.string.cat_training)
    ArticleCategory.NUTRITION.name -> stringResource(R.string.cat_nutrition)
    ArticleCategory.RECOVERY.name -> stringResource(R.string.cat_recovery)
    else -> category
}
