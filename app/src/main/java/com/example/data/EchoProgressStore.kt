package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.HintEconomy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.echoProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "echo_shadow_progress"
)

data class SavedEchoProgress(
    val currentLevelIndex: Int = 0,
    val completedLevelIds: Set<Int> = emptySet(),
    val bestStepsByLevel: Map<Int, Int> = emptyMap(),
    val isSoundEnabled: Boolean = true,
    val isAmbientEnabled: Boolean = true,
    val hintCount: Int = HintEconomy.DEFAULT_INITIAL_HINTS,
    val languageCode: String? = null
)

/**
 * Local offline persistence backed by Jetpack DataStore Preferences.
 * Saves completed levels, best step counts, last played level, and audio/hint preferences
 * across app restarts with zero network or PII collection (Play Data Safety friendly).
 */
class EchoProgressStore(private val context: Context) {

    private object Keys {
        val CURRENT_LEVEL_INDEX = intPreferencesKey("current_level_index")
        val COMPLETED_LEVEL_IDS = stringSetPreferencesKey("completed_level_ids")
        val BEST_STEPS_ENCODED = stringPreferencesKey("best_steps_encoded")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AMBIENT_ENABLED = booleanPreferencesKey("ambient_enabled")
        val HINT_COUNT = intPreferencesKey("hint_count")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val progressFlow: Flow<SavedEchoProgress> = context.echoProgressDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            val completedIds = prefs[Keys.COMPLETED_LEVEL_IDS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()

            val bestSteps = decodeBestSteps(prefs[Keys.BEST_STEPS_ENCODED].orEmpty())

            SavedEchoProgress(
                currentLevelIndex = prefs[Keys.CURRENT_LEVEL_INDEX] ?: 0,
                completedLevelIds = completedIds,
                bestStepsByLevel = bestSteps,
                isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                isAmbientEnabled = prefs[Keys.AMBIENT_ENABLED] ?: true,
                hintCount = (prefs[Keys.HINT_COUNT] ?: HintEconomy.DEFAULT_INITIAL_HINTS).coerceAtLeast(0),
                languageCode = prefs[Keys.APP_LANGUAGE]
            )
        }

    suspend fun saveProgress(
        currentLevelIndex: Int,
        completedLevelIds: Set<Int>,
        bestStepsByLevel: Map<Int, Int>
    ) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL_INDEX] = currentLevelIndex
            prefs[Keys.COMPLETED_LEVEL_IDS] = completedLevelIds.map { it.toString() }.toSet()
            prefs[Keys.BEST_STEPS_ENCODED] = encodeBestSteps(bestStepsByLevel)
        }
    }

    suspend fun saveCurrentLevelIndex(index: Int) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL_INDEX] = index
        }
    }

    suspend fun saveSoundEnabled(enabled: Boolean) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun saveAmbientEnabled(enabled: Boolean) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_ENABLED] = enabled
        }
    }

    suspend fun saveHintCount(count: Int) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.HINT_COUNT] = count.coerceAtLeast(0)
        }
    }

    suspend fun saveLanguageCode(code: String) {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = code
        }
    }

    suspend fun clearProgress() {
        context.echoProgressDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL_INDEX] = 0
            prefs[Keys.COMPLETED_LEVEL_IDS] = emptySet()
            prefs[Keys.BEST_STEPS_ENCODED] = ""
        }
    }

    private fun encodeBestSteps(map: Map<Int, Int>): String {
        if (map.isEmpty()) return ""
        return map.entries.joinToString(",") { (levelId, steps) -> "$levelId:$steps" }
    }

    private fun decodeBestSteps(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        return buildMap {
            raw.split(",").forEach { pair ->
                val parts = pair.split(":")
                if (parts.size == 2) {
                    val levelId = parts[0].toIntOrNull()
                    val steps = parts[1].toIntOrNull()
                    if (levelId != null && steps != null && steps > 0) {
                        put(levelId, steps)
                    }
                }
            }
        }
    }
}
