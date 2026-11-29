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

private val Context.languageDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "language_prefs")

@Singleton
class LanguagePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("selected_language")
        const val LANG_ENGLISH = "en"
        const val LANG_ARABIC  = "ar"
        const val DEFAULT_LANG = LANG_ENGLISH
    }

    /** Emits the persisted language code ("en" or "ar"). Defaults to "en". */
    val selectedLanguage: Flow<String> = context.languageDataStore.data.map { prefs ->
        prefs[LANGUAGE_KEY] ?: DEFAULT_LANG
    }

    /** Persist a new language selection. */
    suspend fun setLanguage(langCode: String) {
        context.languageDataStore.edit { prefs ->
            prefs[LANGUAGE_KEY] = langCode
        }
    }
}