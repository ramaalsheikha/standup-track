package com.example.standuptrackapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val THEME_KEY = stringPreferencesKey("selected_theme")
        const val THEME_LIGHT = "Light"
        const val THEME_DARK = "Dark"
        const val THEME_AUTO = "Auto"
        const val DEFAULT_THEME = THEME_LIGHT
    }

    private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_prefs")

    val selectedTheme: Flow<String> = context.themeDataStore.data.map { prefs ->
        prefs[THEME_KEY] ?: DEFAULT_THEME
    }

    suspend fun setTheme(themeValue: String) {
        context.themeDataStore.edit { prefs ->
            prefs[THEME_KEY] = themeValue
        }
    }

    fun getPersistedThemeSync(): String {
        val prefs = context.getSharedPreferences("theme_cache", Context.MODE_PRIVATE)
        return prefs.getString("theme", DEFAULT_THEME) ?: DEFAULT_THEME
    }

    fun persistThemeSync(themeValue: String) {
        context.getSharedPreferences("theme_cache", Context.MODE_PRIVATE)
            .edit().putString("theme", themeValue).apply()
    }
}
