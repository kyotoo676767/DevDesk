package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentPreset
import com.example.data.model.WorkspaceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.devDeskSettingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "devdesk_preferences"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val ACTIVE_PROJECT_ID = longPreferencesKey("active_project_id")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_initial_data")
    }

    val settingsFlow: Flow<WorkspaceSettings> = context.devDeskSettingsStore.data.map { prefs ->
        WorkspaceSettings(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            accentPreset = prefs[Keys.ACCENT_PRESET] ?: AccentPreset.NAVY.name,
            activeProjectId = prefs[Keys.ACTIVE_PROJECT_ID] ?: -1L
        )
    }

    suspend fun getSettingsOnce(): WorkspaceSettings = settingsFlow.first()

    suspend fun hasSeededInitialData(): Boolean =
        context.devDeskSettingsStore.data.first()[Keys.HAS_SEEDED] ?: false

    suspend fun markSeeded() {
        context.devDeskSettingsStore.edit { it[Keys.HAS_SEEDED] = true }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.devDeskSettingsStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.devDeskSettingsStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setActiveProjectId(projectId: Long) {
        context.devDeskSettingsStore.edit { it[Keys.ACTIVE_PROJECT_ID] = projectId }
    }

    suspend fun applySettings(settings: WorkspaceSettings) {
        context.devDeskSettingsStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = settings.isDarkTheme
            prefs[Keys.ACCENT_PRESET] = AccentPreset.fromName(settings.accentPreset).name
            prefs[Keys.ACTIVE_PROJECT_ID] = settings.activeProjectId
        }
    }

    suspend fun resetSettingsPreservingTheme() {
        context.devDeskSettingsStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROJECT_ID] = -1L
        }
    }
}
