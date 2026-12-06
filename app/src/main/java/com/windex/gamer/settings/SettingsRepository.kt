package com.windex.gamer.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.windexDataStore: DataStore<Preferences> by preferencesDataStore(name = "windex_settings")

data class SettingsState(
    val wallpaper: Int = 0,
    val animations: Boolean = true,
    val showSeconds: Boolean = false,
    val openLibraryOnStart: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val recents: List<String> = emptyList(),
    val appsLaunched: Int = 0,
    val streamingOpened: Boolean = false,
    val controllerSeen: Boolean = false,
    val settingsOpened: Boolean = false
)

/** Preferências persistidas com DataStore. */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER = intPreferencesKey("wallpaper")
        val ANIMATIONS = booleanPreferencesKey("animations")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val OPEN_LIBRARY_ON_START = booleanPreferencesKey("open_library_on_start")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val RECENTS = stringPreferencesKey("recents")
        val APPS_LAUNCHED = intPreferencesKey("apps_launched")
        val STREAMING_OPENED = booleanPreferencesKey("streaming_opened")
        val CONTROLLER_SEEN = booleanPreferencesKey("controller_seen")
        val SETTINGS_OPENED = booleanPreferencesKey("settings_opened")
    }

    private companion object {
        const val MAX_RECENTS = 10
    }

    val settings: Flow<SettingsState> = context.windexDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> prefs.toState() }

    suspend fun setWallpaper(index: Int) = update { it[Keys.WALLPAPER] = index }

    suspend fun setAnimations(enabled: Boolean) = update { it[Keys.ANIMATIONS] = enabled }

    suspend fun setShowSeconds(enabled: Boolean) = update { it[Keys.SHOW_SECONDS] = enabled }

    suspend fun setOpenLibraryOnStart(enabled: Boolean) =
        update { it[Keys.OPEN_LIBRARY_ON_START] = enabled }

    suspend fun toggleFavorite(packageName: String) = update { prefs ->
        val current = prefs[Keys.FAVORITES] ?: emptySet()
        prefs[Keys.FAVORITES] = if (packageName in current) current - packageName else current + packageName
    }

    suspend fun addRecent(packageName: String) = update { prefs ->
        val current = prefs[Keys.RECENTS].orEmpty().split(',').filter { it.isNotBlank() }
        val updated = (listOf(packageName) + current.filter { it != packageName }).take(MAX_RECENTS)
        prefs[Keys.RECENTS] = updated.joinToString(",")
    }

    suspend fun incrementLaunches() = update { prefs ->
        prefs[Keys.APPS_LAUNCHED] = (prefs[Keys.APPS_LAUNCHED] ?: 0) + 1
    }

    suspend fun markStreamingOpened() = update { it[Keys.STREAMING_OPENED] = true }

    suspend fun markControllerSeen() = update { it[Keys.CONTROLLER_SEEN] = true }

    suspend fun markSettingsOpened() = update { it[Keys.SETTINGS_OPENED] = true }

    private suspend fun update(block: (MutablePreferences) -> Unit) {
        runCatching {
            context.windexDataStore.edit { block(it) }
        }
    }

    private fun Preferences.toState() = SettingsState(
        wallpaper = this[Keys.WALLPAPER] ?: 0,
        animations = this[Keys.ANIMATIONS] ?: true,
        showSeconds = this[Keys.SHOW_SECONDS] ?: false,
        openLibraryOnStart = this[Keys.OPEN_LIBRARY_ON_START] ?: false,
        favorites = this[Keys.FAVORITES] ?: emptySet(),
        recents = this[Keys.RECENTS].orEmpty().split(',').filter { it.isNotBlank() },
        appsLaunched = this[Keys.APPS_LAUNCHED] ?: 0,
        streamingOpened = this[Keys.STREAMING_OPENED] ?: false,
        controllerSeen = this[Keys.CONTROLLER_SEEN] ?: false,
        settingsOpened = this[Keys.SETTINGS_OPENED] ?: false
    )
}
