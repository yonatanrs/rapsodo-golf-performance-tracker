package com.yonatan.rapsodogolf.ui.theme

import android.content.Context

object ThemePreferences {
    private const val PREFS_NAME = "rapsodo_theme_preferences"
    private const val KEY_THEME_MODE = "theme_mode"

    fun read(context: Context): AppThemeMode {
        val rawValue = context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_MODE, AppThemeMode.System.name)

        return rawValue
            ?.let { value ->
                runCatching { AppThemeMode.valueOf(value) }.getOrNull()
            }
            ?: AppThemeMode.System
    }

    fun write(context: Context, mode: AppThemeMode) {
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }
}
