package com.example.standuptrackapp.utils

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import com.example.standuptrackapp.data.local.LanguagePreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Returns a localized context that always reflects the currently
     * persisted language — even after the Application context's locale
     * has gone stale between recreate() calls.
     */
    private fun localizedContext(): Context {
        val langCode = LanguageManager.getPersistedLanguage(context)
        val locale = Locale(langCode)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun getString(@StringRes resId: Int): String {
        return localizedContext().getString(resId)
    }

    fun getString(@StringRes resId: Int, vararg formatArgs: Any): String {
        return localizedContext().getString(resId, *formatArgs)
    }
}