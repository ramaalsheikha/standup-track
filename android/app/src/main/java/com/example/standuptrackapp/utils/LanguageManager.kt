package com.example.standuptrackapp.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.example.standuptrackapp.data.local.LanguagePreferences
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageManager @Inject constructor(
    private val languagePreferences: LanguagePreferences
) {
    companion object {

        /**
         * Wrap the given [base] Context so that all resources resolve in [langCode].
         * Call this in Activity.attachBaseContext().
         */
        fun applyLanguage(base: Context, langCode: String): Context {
            val locale = Locale(langCode)
            Locale.setDefault(locale)

            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)

            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                base.createConfigurationContext(config)
            } else {
                @Suppress("DEPRECATION")
                base.resources.updateConfiguration(config, base.resources.displayMetrics)
                base
            }
        }

        /**
         * Convenience: read the persisted language synchronously (for use in
         * attachBaseContext before coroutines are available).
         * Falls back to "en" if nothing is stored.
         */
        fun getPersistedLanguage(context: Context): String {
            val prefs = context.getSharedPreferences("lang_cache", Context.MODE_PRIVATE)
            return prefs.getString(LanguagePreferences.LANGUAGE_KEY.name, LanguagePreferences.DEFAULT_LANG)
                ?: LanguagePreferences.DEFAULT_LANG
        }

        /**
         * Write language to the fast SharedPreferences cache so it can be read
         * synchronously in [attachBaseContext] before DataStore emits.
         */
        fun persistLanguageSync(context: Context, langCode: String) {
            context.getSharedPreferences("lang_cache", Context.MODE_PRIVATE)
                .edit()
                .putString(LanguagePreferences.LANGUAGE_KEY.name, langCode)
                .apply()
        }
    }

    /** Expose the DataStore flow for observers that want reactive updates. */
    val languageFlow = languagePreferences.selectedLanguage

    /** Persist via DataStore AND the sync SharedPreferences cache. */
    suspend fun setLanguage(context: Context, langCode: String) {
        languagePreferences.setLanguage(langCode)
        persistLanguageSync(context, langCode)
    }
}