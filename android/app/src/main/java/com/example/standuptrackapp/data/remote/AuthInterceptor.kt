package com.example.standuptrackapp.data.remote

import android.util.Log
import com.example.standuptrackapp.data.local.TokenManager
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider (for future use)
) : Interceptor {

    companion object {
        private const val TAG = "AuthInterceptor"
        private const val AUTH_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = try {
            runBlocking {
                tokenManager.getToken().first()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving token: ${e.message}", e)
            null
        }

        val request = chain.request().newBuilder()

        token?.let {
            if (it.isNotBlank()) {
                request.addHeader(AUTH_HEADER, "$BEARER_PREFIX$it")
                Log.d(TAG, "Added auth token to request: ${chain.request().url}")
            } else {
                Log.w(TAG, "Token is blank, skipping auth header")
            }
        } ?: run {
            Log.d(TAG, "No token available for request: ${chain.request().url}")
        }

        val response = try {
            chain.proceed(request.build())
        } catch (e: Exception) {
            Log.e(TAG, "Network error during request: ${e.message}", e)
            throw e
        }

        // Log response status for debugging
        if (!response.isSuccessful) {
            Log.w(TAG, "Request failed: ${response.code} - ${response.message}")
        }

        return response
    }
}