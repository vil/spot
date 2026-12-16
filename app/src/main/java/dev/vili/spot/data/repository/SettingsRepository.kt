package dev.vili.spot.data.repository

import android.content.Context
import android.content.SharedPreferences
import dev.vili.spot.ui.viewmodel.ThemeMode

class SettingsRepository(context: Context) {
    private val preferences: SharedPreferences = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    fun getShowTaxIncluded(): Boolean = preferences.getBoolean(KEY_SHOW_TAX_INCLUDED, true)

    fun setShowTaxIncluded(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_TAX_INCLUDED, enabled).apply()
    }

    fun getThemeMode(): ThemeMode {
        val storedMode = preferences.getString(KEY_THEME_MODE, null)
        return storedMode?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getShowElectricityEmojis(): Boolean =
        preferences.getBoolean(KEY_SHOW_ELECTRICITY_EMOJIS, true)

    fun setShowElectricityEmojis(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_SHOW_ELECTRICITY_EMOJIS, enabled).apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "app_settings"
        const val KEY_SHOW_TAX_INCLUDED = "show_tax_included"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_SHOW_ELECTRICITY_EMOJIS = "show_electricity_emojis"
    }
}
