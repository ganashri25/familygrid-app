package com.familygrid.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight SharedPreferences-backed helper for auth status and app preferences
 * (Dark Mode and Measurement Units).
 */
class AuthPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun setLoggedIn(loggedIn: Boolean) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun getMeasurementUnit(): String = prefs.getString(KEY_UNIT, "cm") ?: "cm"

    fun setMeasurementUnit(unit: String) {
        prefs.edit().putString(KEY_UNIT, unit).apply()
    }

    fun getLocalDisplayName(): String = prefs.getString(KEY_DISPLAY_NAME, "").orEmpty()

    fun setLocalDisplayName(name: String) {
        prefs.edit().putString(KEY_DISPLAY_NAME, name.trim()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "familygrid_auth_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_UNIT = "measurement_unit"
        private const val KEY_DISPLAY_NAME = "local_display_name"
    }
}
