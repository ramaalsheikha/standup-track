package com.standuptrack.app.i18n

/**
 * Resolves error-message keys to the correct localized string.
 *
 * Usage (inside any Ktor route handler):
 *
 *   val lang  = call.attributes.getOrNull(LanguageKey) ?: "en"
 *   val msg   = LocalizedMessageGenerator.get("user_not_found", lang)
 *   call.respond(HttpStatusCode.NotFound, mapOf("error" to msg))
 */
object LocalizedMessageGenerator {

    /**
     * Return the localized string for [key] in [langCode].
     * Falls back to the English string, then to a formatted unknown-key message.
     */
    fun get(key: String, langCode: String): String {
        val bundle = ErrorMessageBundle.bundleFor(langCode)
        return bundle[key]
            ?: ErrorMessageBundle.english[key]
            ?: "Unknown error ($key)"
    }

    /**
     * Map an HTTP status code to the closest generic key and resolve it.
     * Useful for endpoints that don't yet have fine-grained error keys.
     */
    fun fromStatusCode(statusCode: Int, langCode: String): String {
        val key = when (statusCode) {
            400  -> "bad_request"
            401  -> "unauthorized"
            403  -> "forbidden"
            404  -> "not_found"
            409  -> "conflict"
            422  -> "unprocessable"
            429  -> "too_many_requests"
            500  -> "internal_error"
            503  -> "service_unavailable"
            504  -> "timeout"
            else -> "unknown_error"
        }
        return get(key, langCode)
    }
}