package com.example.noteapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.ui.theme.isSystemInDarkTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.noteAppDataStore: DataStore<Preferences> by preferencesDataStore(name = "noteapp_theme")

class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = application.noteAppDataStore
    private val keyDark = booleanPreferencesKey("dark_mode_enabled")

    val isDarkTheme = dataStore.data
        .map { prefs ->
            prefs[keyDark] ?: application.isSystemInDarkTheme()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = application.isSystemInDarkTheme(),
        )

    fun toggleDarkTheme() {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                val current = prefs[keyDark] ?: getApplication<Application>().isSystemInDarkTheme()
                prefs[keyDark] = !current
            }
        }
    }
}
