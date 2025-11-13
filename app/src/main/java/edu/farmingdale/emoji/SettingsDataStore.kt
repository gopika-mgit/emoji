package edu.farmingdale.emoji.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Creates one DataStore instance bound to the app Context.
// This is where your key–value preferences will be stored.
val Context.settingsDataStore by preferencesDataStore(name = "settings")

/**
 * Handles saving and retrieving simple app settings.
 * For this assignment, it stores whether Dark Mode is enabled or not.
 */
class SettingsRepository(private val context: Context) {

    // Define preference keys
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    /** A Flow that emits true/false depending on the stored dark mode value. */
    val darkModeFlow: Flow<Boolean> =
        context.settingsDataStore.data.map { prefs ->
            // Default is false (light mode)
            prefs[Keys.DARK_MODE] ?: false
        }

    /** Updates the dark mode value in DataStore. */
    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }
}