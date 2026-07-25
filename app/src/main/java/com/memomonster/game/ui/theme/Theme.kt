package com.memomonster.game.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = MonsterPurple,
    onPrimary = Color.White,
    secondary = MonsterOrange,
    onSecondary = Color.White,
    tertiary = MonsterTeal,
    background = CreamBackground,
    onBackground = TextDark,
    surface = CardFaceColor,
    onSurface = TextDark,
)

private val DarkColors = darkColorScheme(
    primary = MonsterPurple,
    onPrimary = Color.White,
    secondary = MonsterOrange,
    onSecondary = Color.White,
    tertiary = MonsterTeal,
    background = Color(0xFF241B33),
    onBackground = Color(0xFFF3ECFF),
    surface = Color(0xFF322646),
    onSurface = Color(0xFFF3ECFF),
)

@Composable
fun MemoMonsterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
