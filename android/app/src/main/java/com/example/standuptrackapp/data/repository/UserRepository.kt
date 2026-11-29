package com.example.standuptrackapp.data.repository

import android.util.Log
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.remote.dto.CreateUserRequest
import com.example.standuptrackapp.data.remote.dto.ProfileResponse
import com.example.standuptrackapp.data.remote.dto.SendCredentialsRequest
import com.example.standuptrackapp.data.remote.dto.SendCredentialsResponse
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val apiService: ApiService,
    private val resourceProvider: ResourceProvider,
    private val apiErrorHandler: ApiErrorHandler  // Add injected ApiErrorHandler
) {

    fun getProfile(): Flow<Resource<ProfileResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProfile()
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun getUsers(): Flow<Resource<List<UserResponse>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getUsers()
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun getUserById(userId: String): Flow<Resource<UserResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getUserById(userId)
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun createUser(request: CreateUserRequest): Flow<Resource<UserResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.createUser(request)
            Log.d("UserRepository", "Create user response code: ${response.code()}")
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                Log.e("UserRepository", "Create user error: $errorMessage")
                emit(Resource.Error(errorMessage))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: Exception) {
            Log.e("UserRepository", "Create user exception", e)
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun updateUserInfo(userId: String, name: String, email: String): Flow<Resource<UserResponse>> = flow {
        emit(Resource.Loading())
        try {
            val body = mutableMapOf<String, String>()
            if (name.isNotBlank()) body["name"] = name
            if (email.isNotBlank()) body["email"] = email
            val response = apiService.updateUserInfo(userId, body)
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun updateUserRole(userId: String, newRole: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.updateUserRole(userId, mapOf("role" to newRole))
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun sendCredentials(request: SendCredentialsRequest): Flow<Resource<SendCredentialsResponse>> = flow {
        emit(Resource.Loading())
        Log.d("UserRepository", "Sending credentials to: ${request.recipientEmail}")
        try {
            val response = apiService.sendCredentials(request)
            Log.d("UserRepository", "Send credentials response code: ${response.code()}")
            if (response.isSuccessful) {
                response.body()?.let {
                    Log.d("UserRepository", "Credentials sent successfully: ${it.message}")
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                Log.e("UserRepository", "Send credentials error: $errorMessage")
                emit(Resource.Error(errorMessage))
            }
        } catch (e: HttpException) {
            val errorMessage = apiErrorHandler.getErrorMessageForStatusCode(e.code())
            Log.e("UserRepository", "HTTP exception: $errorMessage", e)
            emit(Resource.Error(errorMessage))
        } catch (e: IOException) {
            Log.e("UserRepository", "Network error", e)
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: Exception) {
            Log.e("UserRepository", "Unexpected error: ${e.message}", e)
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }

    fun deleteUser(userId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.deleteAccount(userId)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun deleteOwnerByOwner(userId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.deleteOwnerByOwner(userId)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }
}