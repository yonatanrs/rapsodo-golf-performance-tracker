package com.yonatan.rapsodogolf.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
enum class AppThemeMode {
    System,
    Light,
    Dark
}

@Immutable
data class ThemeController(
    val mode: AppThemeMode = AppThemeMode.System,
    val isDark: Boolean = false,
    val onModeChange: (AppThemeMode) -> Unit = {}
) {
    val modeLabel: String
        get() = if (isDark) "Mode · Dark" else "Mode · Light"

    fun toggleLightDark() {
        onModeChange(
            if (isDark) AppThemeMode.Light else AppThemeMode.Dark
        )
    }
}

val LocalThemeController = compositionLocalOf { ThemeController() }

private val DarkColors = darkColorScheme(
    primary = SportGreen,
    secondary = ElectricBlue,
    tertiary = PurpleAccent,
    background = RapsodoNavy,
    surface = RapsodoSurface,
    surfaceVariant = RapsodoSurfaceVariant,
    onPrimary = RapsodoNavy,
    onSecondary = RapsodoNavy,
    onTertiary = Color.White,
    onBackground = RapsodoText,
    onSurface = RapsodoText,
    onSurfaceVariant = RapsodoMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = PurpleAccent,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

@Composable
fun RapsodoGolfTheme(
    themeMode: AppThemeMode = AppThemeMode.System,
    dynamicColor: Boolean = false,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        AppThemeMode.System -> systemDark
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDarkTheme -> DarkColors
        else -> LightColors
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalThemeController provides ThemeController(
            mode = themeMode,
            isDark = useDarkTheme,
            onModeChange = onThemeModeChange
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RapsodoTypography,
            content = content
        )
    }
}
