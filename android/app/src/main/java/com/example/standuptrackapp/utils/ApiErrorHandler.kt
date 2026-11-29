package com.example.standuptrackapp.utils

import android.util.Log
import com.example.standuptrackapp.R
import org.json.JSONObject
import retrofit2.Response

class ApiErrorHandler(
    private val resourceProvider: ResourceProvider
) {
    private val TAG = "ApiErrorHandler"

    /**
     * Extract user-friendly error message from API error response
     */
    fun extractErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrEmpty()) {
            return resourceProvider.getString(R.string.error_unknown_occurred)
        }

        return try {
            val jsonObject = JSONObject(errorBody)

            // Try to get "error" field first (most common)
            jsonObject.optString("error")
                .takeIf { it.isNotEmpty() }
            // Then try "message" field
                ?: jsonObject.optString("message")
                    .takeIf { it.isNotEmpty() }
                // Then try "detail" field
                ?: jsonObject.optString("detail")
                    .takeIf { it.isNotEmpty() }
                // Fallback
                ?: resourceProvider.getString(R.string.error_occurred)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing error body: $errorBody", e)
            resourceProvider.getString(R.string.error_occurred)
        }
    }

    /**
     * Extract error message from Retrofit Response
     */
    fun <T> getErrorMessage(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            extractErrorMessage(errorBody)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting error message from response", e)
            resourceProvider.getString(R.string.error_occurred)
        }
    }

    /**
     * Map HTTP status codes to user-friendly messages
     */
    fun getErrorMessageForStatusCode(statusCode: Int, customMessage: String? = null): String {
        return when (statusCode) {
            400 -> customMessage ?: resourceProvider.getString(R.string.error_400)
            401 -> customMessage ?: resourceProvider.getString(R.string.error_401)
            403 -> customMessage ?: resourceProvider.getString(R.string.error_403)
            404 -> customMessage ?: resourceProvider.getString(R.string.error_404)
            409 -> customMessage ?: resourceProvider.getString(R.string.error_409)
            422 -> customMessage ?: resourceProvider.getString(R.string.error_422)
            429 -> resourceProvider.getString(R.string.error_429)
            500 -> resourceProvider.getString(R.string.error_500)
            502, 503 -> resourceProvider.getString(R.string.error_503)
            504 -> resourceProvider.getString(R.string.error_504)
            else -> customMessage ?: resourceProvider.getString(R.string.error_occurred_try_again)
        }
    }

    /**
     * Get user-friendly error message with fallback to status code message
     */
    fun <T> getUserFriendlyError(response: Response<T>): String {
        // First try to extract message from error body
        val errorMessage = getErrorMessage(response)

        // If we got a generic message, try to provide better context based on status code
        return if (errorMessage == resourceProvider.getString(R.string.error_occurred)) {
            getErrorMessageForStatusCode(response.code())
        } else {
            errorMessage
        }
    }
}