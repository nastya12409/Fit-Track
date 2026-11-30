package com.example.fitnesstracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Фірмова палітра Fit-Track: синій, слейт, мов — ті самі кольори, що й картки розділів у Firestore
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA6B8E4), // світло-синій
    secondary = Color(0xFFC9A9C8),// світлий мов
    tertiary = Color(0xFFA8AFC4), // світлий слейт
    background = Color(0xFF121318) // майже чорний
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF5E73A9), // Fit-Track синій
    onPrimary = Color.White,
    secondary = Color(0xFF8A6A89),// мов
    tertiary = Color(0xFF6E7488), // слейт
    background = Color(0xFFF7F8FC) // м'який білий
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color вимкнено: кольори завжди фірмові, скріншоти для звіту виходять однаковими
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}