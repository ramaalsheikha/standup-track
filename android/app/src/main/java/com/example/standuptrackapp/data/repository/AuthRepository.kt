package com.example.standuptrackapp.data.repository

import android.util.Log
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.TokenManager
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.remote.dto.*
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    private val resourceProvider: ResourceProvider,
    private val apiErrorHandler: ApiErrorHandler  // Add injected ApiErrorHandler
) {

    fun login(email: String, password: String): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        Log.d("AuthRepository", "Login attempt for: $email")

        try {
            val response = apiService.login(LoginRequest(email, password))
            Log.d("AuthRepository", "Login response code: ${response.code()}")

            if (response.isSuccessful) {
                val authResponse = response.body()
                if (authResponse != null) {
                    Log.d("AuthRepository", "Login successful")
                    tokenManager.saveToken(authResponse.token)
                    tokenManager.saveUserId(authResponse.userId)
                    emit(Resource.Success(authResponse))
                } else {
                    emit(Resource.Error(resourceProvider.getString(R.string.empty_response_from_server)))
                }
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                Log.e("AuthRepository", "Login failed: $errorMessage")
                emit(Resource.Error(errorMessage))
            }
        } catch (e: IOException) {
            Log.e("AuthRepository", "Login IOException", e)
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: HttpException) {
            Log.e("AuthRepository", "Login HttpException", e)
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: Exception) {
            Log.e("AuthRepository", "Login Exception", e)
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun register(
        email: String,
        password: String,
        name: String,
        organizationName: String
    ): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        Log.d("AuthRepository", "Register attempt for: $email")

        try {
            val request = RegisterRequest(email, password, name, organizationName)
            val response = apiService.register(request)
            Log.d("AuthRepository", "Register response code: ${response.code()}")

            if (response.isSuccessful) {
                val authResponse = response.body()
                if (authResponse != null) {
                    Log.d("AuthRepository", "Registration successful")
                    try {
                        tokenManager.saveToken(authResponse.token)
                        tokenManager.saveUserId(authResponse.userId)
                        emit(Resource.Success(authResponse))
                    } catch (e: Exception) {
                        Log.e("AuthRepository", "Error saving token", e)
                        emit(Resource.Error(resourceProvider.getString(R.string.failed_to_save_authentication_data)))
                    }
                } else {
                    emit(Resource.Error(resourceProvider.getString(R.string.empty_response_from_server)))
                }
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                Log.e("AuthRepository", "Registration failed: $errorMessage")
                emit(Resource.Error(errorMessage))
            }
        } catch (e: IOException) {
            Log.e("AuthRepository", "Register IOException", e)
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: HttpException) {
            Log.e("AuthRepository", "Register HttpException", e)
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: Exception) {
            Log.e("AuthRepository", "Register Exception", e)
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun forgotPassword(email: String): Flow<Resource<ForgotPasswordResponse>> = flow {
        emit(Resource.Loading())
        Log.d("AuthRepository", "Forgot password for: $email")

        try {
            val requestBody = mapOf("email" to email)
            val response = apiService.forgotPassword(requestBody)
            Log.d("AuthRepository", "Forgot password response code: ${response.code()}")

            if (response.isSuccessful) {
                val body = response.body()
                val message = body?.get("message") ?: resourceProvider.getString(R.string.password_reset_email_sent)
                val otpKey = body?.get("otpKey") ?: ""
                val otp = body?.get("otp")

                if (otpKey.isNotEmpty()) {
                    emit(Resource.Success(ForgotPasswordResponse(message, otpKey, otp)))
                } else {
                    emit(Resource.Error(resourceProvider.getString(R.string.invalid_server_response)))
                }
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                Log.e("AuthRepository", "Forgot password failed: $errorMessage")
                emit(Resource.Error(errorMessage))
            }
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun verifyOtp(otpKey: String, otp: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        Log.d("AuthRepository", "Verifying OTP")

        try {
            val request = VerifyOtpRequest(otpKey, otp)
            val response = apiService.verifyOtp(request)

            if (response.isSuccessful) {
                val message = response.body()?.get("message") ?: resourceProvider.getString(R.string.otp_verified)
                emit(Resource.Success(message))
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.error_occurred_try_again)))
        }
    }

    fun resetPassword(otpKey: String, otp: String, newPassword: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())

        try {
            val request = ResetPasswordRequest(otpKey, otp, newPassword)
            val response = apiService.resetPassword(request)

            if (response.isSuccessful) {
                val message = response.body()?.get("message") ?: resourceProvider.getString(R.string.password_reset_successfully)
                emit(Resource.Success(message))
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.error_occurred_try_again)))
        }
    }

    fun logout(): Flow<Resource<String>> = flow {
        emit(Resource.Loading())

        // Clear tokens first
        tokenManager.clearTokens()

        try {
            val response = apiService.logout()
            if (response.isSuccessful) {
                val message = response.body()?.get("message") ?: resourceProvider.getString(R.string.logged_out_successfully)
                emit(Resource.Success(message))
            } else {
                // Already cleared tokens, so logout is successful
                emit(Resource.Success(resourceProvider.getString(R.string.logged_out_successfully)))
            }
        } catch (e: Exception) {
            // Already cleared tokens, so logout is successful
            emit(Resource.Success(resourceProvider.getString(R.string.logged_out_successfully)))
        }
    }

    fun deleteAccount(id: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())

        try {
            val response = apiService.deleteAccount(id)

            if (response.isSuccessful) {
                tokenManager.clearTokens()
                val message = response.body()?.get("message") ?: resourceProvider.getString(R.string.account_deleted_successfully)
                emit(Resource.Success(message))
            } else {
                // Use injected apiErrorHandler
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                emit(Resource.Error(errorMessage))
            }
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun isLoggedIn(): Flow<Boolean> = flow {
        tokenManager.getToken().collect { token ->
            emit(!token.isNullOrEmpty())
        }
    }

    fun updateProfile(name: String?, organizationName: String?): Flow<Resource<ProfileResponse>> = flow {
        emit(Resource.Loading())
        try {
            val request = UpdateProfileRequest(name = name, avatarUrl = null, organizationName = organizationName)
            val response = apiService.updateProfile(request)
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response_from_server)))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }
}