package com.standuptrack.app.i18n

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.util.*

/**
 * Call attribute key that holds the resolved language code for the current request.
 *
 * Read it anywhere in a route handler:
 *   val lang = call.attributes.getOrNull(LanguageKey) ?: "en"
 */
val LanguageKey = AttributeKey<String>("language")

/**
 * Ktor plugin that reads the [Accept-Language] request header, resolves it to
 * a supported language code ("en" or "ar"), and stores it in [LanguageKey] so
 * that downstream route handlers can return localized error messages without
 * duplicating header-parsing logic.
 *
 * Supported language codes: "en" (default), "ar".
 * Any unrecognised or absent header value falls back to "en".
 *
 * Installation (in Application.kt / plugins setup):
 *
 *   install(LanguageMiddleware)
 */
val LanguageMiddleware = createApplicationPlugin(name = "LanguageMiddleware") {
    onCall { call ->
        val acceptLanguage = call.request.header("Accept-Language") ?: ""
        val resolved = resolveLanguage(acceptLanguage)
        call.attributes.put(LanguageKey, resolved)
    }
}

/**
 * Parse a raw Accept-Language header value and return the best-matching
 * supported language code.
 *
 * Examples:
 *   "ar"          → "ar"
 *   "ar-SA,ar;q=0.9,en;q=0.8"  → "ar"
 *   "en-US,en;q=0.9"            → "en"
 *   ""  / null                  → "en"
 */
internal fun resolveLanguage(header: String): String {
    val supported = setOf("en", "ar")

    // Split by comma, strip quality values, take primary language subtag
    val candidates = header.split(",")
        .map { part ->
            part.trim()
                .substringBefore(";")   // drop ;q=0.x
                .trim()
                .substringBefore("-")   // keep only primary tag
                .lowercase()
        }
        .filter { it.isNotEmpty() }

    // Return first supported match, defaulting to "en"
    return candidates.firstOrNull { it in supported } ?: "en"
}