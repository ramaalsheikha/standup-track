package com.example.standuptrackapp.presentation.base

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.example.standuptrackapp.utils.LanguageManager

/**
 * All Activities in the app should extend BaseActivity.
 * It overrides attachBaseContext() to apply the persisted language
 * before any layout inflation happens, ensuring every string resource
 * and RTL/LTR direction is applied correctly.
 *
 * Usage in MainActivity:
 *   class MainActivity : BaseActivity() { ... }
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val langCode = LanguageManager.getPersistedLanguage(newBase)
        val localizedContext = LanguageManager.applyLanguage(newBase, langCode)
        super.attachBaseContext(localizedContext)
    }
}