package com.coolbean.dailypractice.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.migrations.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val LEGACY_PREFS_NAME = "TimeWorkout"
private const val LEGACY_KEY_SECONDS = "THOIGIAN"

private val KEY_SECONDS = intPreferencesKey("hold_seconds")

/**
 * Chuyển cài đặt của bản cũ (SharedPreferences "TimeWorkout") sang DataStore.
 * Chỉ lấy thời lượng; mức độ khó bản cũ lưu bằng ID view của RadioButton nên vô nghĩa,
 * ta suy ngược lại từ số giây.
 */
private fun legacyMigration(context: Context) = SharedPreferencesMigration<Preferences>(
    context = context,
    sharedPreferencesName = LEGACY_PREFS_NAME,
    keysToMigrate = setOf(LEGACY_KEY_SECONDS),
) { legacy, current ->
    val seconds = legacy.getInt(LEGACY_KEY_SECONDS, Difficulty.DEFAULT.seconds)
    current.toMutablePreferences().apply {
        this[KEY_SECONDS] = Difficulty.fromSeconds(seconds).seconds
    }.toPreferences()
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    produceMigrations = { context -> listOf(legacyMigration(context)) },
)

/** Cài đặt của người dùng. Dữ liệu người dùng cũ được giữ nguyên qua bước migration ở trên. */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val difficulty: Flow<Difficulty> = dataStore.data.map { prefs ->
        Difficulty.fromSeconds(prefs[KEY_SECONDS] ?: Difficulty.DEFAULT.seconds)
    }

    suspend fun setDifficulty(difficulty: Difficulty) {
        dataStore.edit { prefs -> prefs[KEY_SECONDS] = difficulty.seconds }
    }
}
