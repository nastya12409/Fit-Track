package com.example.fitnesstracker.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.R

// П'ять вкладок нижньої навігації
enum class Tab(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    HOME("list", R.string.nav_home, R.drawable.ic_ft_home),
    FOOD("food", R.string.nav_food, R.drawable.ic_ft_food),
    WORKOUTS("workouts", R.string.nav_workouts, R.drawable.ic_ft_dumbbell),
    HABITS("habits", R.string.nav_habits, R.drawable.ic_ft_check_circle),
    MEASURE("measurements", R.string.nav_measure, R.drawable.ic_ft_chart)
}

@Composable
fun FitNavigationBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Column {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            Tab.entries.forEach { tab ->
                FitNavigationItem(tab, tab == selected) { onSelect(tab) }
            }
        }
    }
}

// Власний елемент: у стандартного не змінюється розмір індикатора (у макеті 56×30)
@Composable
private fun RowScope.FitNavigationItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val color =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 80.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}
