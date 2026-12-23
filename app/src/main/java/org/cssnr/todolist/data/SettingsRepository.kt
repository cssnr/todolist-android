package org.cssnr.todolist.data

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT;

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_OPEN_LAST_LIST = booleanPreferencesKey("auto_open_last_list")
        val SELECT_LIST_AFTER_ADD = booleanPreferencesKey("select_list_after_add")
        val LAST_OPENED_LIST_ID = longPreferencesKey("last_opened_list_id")
        val SHOW_SEARCH_CATEGORIES = booleanPreferencesKey("show_search_categories")
        val TITLE_CASE_INPUT = booleanPreferencesKey("title_case_input")
        val SEARCH_START_OF_WORDS_ONLY = booleanPreferencesKey("search_start_of_words_only")
        val FULL_WIDTH_STRIKETHROUGH = booleanPreferencesKey("full_width_strikethrough")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SEED_HUE = floatPreferencesKey("seed_hue")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        const val CRASH_REPORTING = "acra.enable"
        const val CRASH_DISABLE_COUNT = "ui_acra_disable_count"
    }

    @Suppress("DEPRECATION")
    private val acraPreferences: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context)

    val autoOpenLastList: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.AUTO_OPEN_LAST_LIST] ?: true }

    val selectListAfterAdd: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.SELECT_LIST_AFTER_ADD] ?: true }

    val lastOpenedListId: Flow<Long?> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LAST_OPENED_LIST_ID] }

    val showSearchCategories: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.SHOW_SEARCH_CATEGORIES] ?: true }

    val titleCaseInput: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.TITLE_CASE_INPUT] ?: true }

    val searchStartOfWordsOnly: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.SEARCH_START_OF_WORDS_ONLY] ?: false }

    val fullWidthStrikethrough: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.FULL_WIDTH_STRIKETHROUGH] ?: false }

    val dynamicColor: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.DYNAMIC_COLOR] ?: true }

    val seedHue: Flow<Float> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.SEED_HUE] ?: DEFAULT_SEED_HUE }

    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data
        .map { preferences -> ThemeMode.fromName(preferences[Keys.THEME_MODE]) }

    val pureBlack: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.PURE_BLACK] ?: false }

    val crashReporting: Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.CRASH_REPORTING) {
                trySend(acraPreferences.getBoolean(Keys.CRASH_REPORTING, true))
            }
        }
        acraPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(acraPreferences.getBoolean(Keys.CRASH_REPORTING, true))
        awaitClose { acraPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val crashDisableCount: Flow<Int> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Keys.CRASH_DISABLE_COUNT) {
                trySend(acraPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0))
            }
        }
        acraPreferences.registerOnSharedPreferenceChangeListener(listener)
        trySend(acraPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0))
        awaitClose { acraPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    suspend fun setAutoOpenLastList(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.AUTO_OPEN_LAST_LIST] = enabled
        }
    }

    suspend fun setSelectListAfterAdd(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SELECT_LIST_AFTER_ADD] = enabled
        }
    }

    suspend fun setShowSearchCategories(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SHOW_SEARCH_CATEGORIES] = enabled
        }
    }

    suspend fun setTitleCaseInput(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.TITLE_CASE_INPUT] = enabled
        }
    }

    suspend fun setSearchStartOfWordsOnly(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SEARCH_START_OF_WORDS_ONLY] = enabled
        }
    }

    suspend fun setFullWidthStrikethrough(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.FULL_WIDTH_STRIKETHROUGH] = enabled
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setSeedHue(hue: Float) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.SEED_HUE] = hue
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setPureBlack(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.PURE_BLACK] = enabled
        }
    }

    fun setCrashReporting(enabled: Boolean) {
        acraPreferences.edit().putBoolean(Keys.CRASH_REPORTING, enabled).apply()
    }

    fun confirmCrashReportingDisable() {
        acraPreferences.edit()
            .putBoolean(Keys.CRASH_REPORTING, false)
            .putInt(
                Keys.CRASH_DISABLE_COUNT,
                acraPreferences.getInt(Keys.CRASH_DISABLE_COUNT, 0) + 1
            )
            .apply()
    }

    suspend fun setLastOpenedListId(listId: Long) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LAST_OPENED_LIST_ID] = listId
        }
    }

    companion object {
        // Hue of TodoList blue (#16A1E0) on the vivid (S=V=1) picker ramp.
        const val DEFAULT_SEED_HUE = 198.71f
        const val MAX_CRASH_DISABLE_PROMPTS = 2
    }
}