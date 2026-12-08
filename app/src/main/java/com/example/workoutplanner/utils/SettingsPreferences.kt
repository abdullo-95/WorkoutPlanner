package com.example.workoutplanner.utils

import android.content.Context
import com.example.workoutplanner.ui.theme.ThemePalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("workout_settings", Context.MODE_PRIVATE)
    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    var isDarkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", true)
        set(value) = prefs.edit().putBoolean("dark_theme", value).apply()

    var themePalette: ThemePalette
        get() {
            val name = prefs.getString("theme_palette", ThemePalette.CYBER_LIME.name)
            return ThemePalette.entries.find { it.name == name } ?: ThemePalette.CYBER_LIME
        }
        set(value) = prefs.edit().putString("theme_palette", value.name).apply()

    var remindersEnabled: Boolean
        get() = prefs.getBoolean("reminders_enabled", false)
        set(value) = prefs.edit().putBoolean("reminders_enabled", value).apply()

    var reminderIntervalHours: Long
        get() = prefs.getLong("reminder_interval_hours", 24L)
        set(value) = prefs.edit().putLong("reminder_interval_hours", value).apply()

    var waterMlToday: Int
        get() {
            val today = dayFormat.format(Date())
            val savedDate = prefs.getString("water_date", "")
            return if (savedDate == today) prefs.getInt("water_ml", 0) else 0
        }
        set(value) {
            val today = dayFormat.format(Date())
            prefs.edit()
                .putString("water_date", today)
                .putInt("water_ml", value.coerceAtLeast(0))
                .apply()
        }
}
