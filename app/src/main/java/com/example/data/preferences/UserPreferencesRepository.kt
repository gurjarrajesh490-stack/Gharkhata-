package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gharkhata_settings"
)

class UserPreferencesRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_preference")

    val themePreference: Flow<ThemePreference> = context.userPreferencesDataStore.data.map { prefs ->
        ThemePreference.fromId(prefs[themeKey])
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[themeKey] = preference.id
        }
    }
}
