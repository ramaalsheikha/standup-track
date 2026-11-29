package com.example.standuptrackapp.data.repository

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class HelpRepository @Inject constructor(
    private val apiService: ApiService,
    private val resourceProvider: ResourceProvider,
    private val apiErrorHandler: ApiErrorHandler
) {
    fun sendSupportMessage(
        title: String,
        message: String
    ): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val request = mapOf("title" to title, "message" to message)
            val response = apiService.sendSupportMessage(request)
            if (response.isSuccessful) {
                emit(
                    Resource.Success(
                        response.body()?.get("message")
                            ?: resourceProvider.getString(R.string.success_message_sent)
                    )
                )
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (_: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (_: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (_: Exception) {
            emit(Resource.Error(resourceProvider.getString(R.string.unexpected_error_occurred)))
        }
    }
}
