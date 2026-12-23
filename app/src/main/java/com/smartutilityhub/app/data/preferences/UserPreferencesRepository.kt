package com.smartutilityhub.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_utility_settings")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class CalcHistoryEntry(
    val expression: String,
    val result: String,
    val timestamp: Long
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val is24HourFormat: Boolean = false,
    val showSeconds: Boolean = true,
    val hapticFeedback: Boolean = true,
    val userName: String = "",
    val hasSeededSampleData: Boolean = false,
    val calcHistory: List<CalcHistoryEntry> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour_format")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val USER_NAME = stringPreferencesKey("user_name")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_sample_data")
        val CALC_HISTORY = stringPreferencesKey("calc_history_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
            UserPreferences(
                themeMode = themeMode,
                dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                is24HourFormat = prefs[Keys.IS_24_HOUR] ?: false,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
                hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
                userName = prefs[Keys.USER_NAME] ?: "",
                hasSeededSampleData = prefs[Keys.HAS_SEEDED] ?: false,
                calcHistory = decodeHistory(prefs[Keys.CALC_HISTORY])
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun set24HourFormat(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_24_HOUR] = enabled }
    }

    suspend fun setShowSeconds(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun markSampleDataSeeded() {
        context.dataStore.edit { it[Keys.HAS_SEEDED] = true }
    }

    suspend fun addCalcHistory(expression: String, result: String) {
        context.dataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.CALC_HISTORY]).toMutableList()
            current.add(0, CalcHistoryEntry(expression, result, System.currentTimeMillis()))
            val trimmed = current.take(MAX_HISTORY_ITEMS)
            prefs[Keys.CALC_HISTORY] = encodeHistory(trimmed)
        }
    }

    suspend fun clearCalcHistory() {
        context.dataStore.edit { it[Keys.CALC_HISTORY] = "[]" }
    }

    private fun encodeHistory(items: List<CalcHistoryEntry>): String {
        val array = JSONArray()
        items.forEach { entry ->
            val obj = JSONObject()
            obj.put("e", entry.expression)
            obj.put("r", entry.result)
            obj.put("t", entry.timestamp)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(raw: String?): List<CalcHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                CalcHistoryEntry(
                    expression = obj.optString("e"),
                    result = obj.optString("r"),
                    timestamp = obj.optLong("t")
                )
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val MAX_HISTORY_ITEMS = 30
    }
}
