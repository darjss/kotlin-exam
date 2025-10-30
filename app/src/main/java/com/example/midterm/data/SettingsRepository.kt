package com.example.midterm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    private companion object {
        val DISPLAY_MODE_KEY = intPreferencesKey("display_mode")
    }
    
    val displayMode: Flow<Int> = dataStore.data.map { preferences ->
        preferences[DISPLAY_MODE_KEY] ?: 0
    }
    
    suspend fun saveDisplayMode(mode: Int) {
        dataStore.edit { preferences ->
            preferences[DISPLAY_MODE_KEY] = mode
        }
    }
}
