package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MithaqGold,
    secondary = MithaqTealLight,
    tertiary = MithaqGoldLight,
    background = MithaqTealDark,
    surface = MithaqTeal,
    onPrimary = MithaqTealDark,
    onSecondary = MithaqCreamBg,
    onTertiary = MithaqTealDark,
    onBackground = MithaqCreamBg,
    onSurface = MithaqCreamBg,
    error = MithaqError
)

private val LightColorScheme = lightColorScheme(
    primary = MithaqTeal,
    secondary = MithaqGold,
    tertiary = MithaqTealLight,
    background = MithaqCreamBg,
    surface = MithaqCardBg,
    onPrimary = MithaqCardBg,
    onSecondary = MithaqCharcoal,
    onTertiary = MithaqCardBg,
    onBackground = MithaqCharcoal,
    onSurface = MithaqCharcoal,
    error = MithaqError
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
