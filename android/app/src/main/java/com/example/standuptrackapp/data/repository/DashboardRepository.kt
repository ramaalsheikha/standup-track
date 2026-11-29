package com.example.standuptrackapp.data.repository

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.remote.dto.DashboardStatsResponse
import com.example.standuptrackapp.data.remote.dto.RecentActivityResponse
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class DashboardRepository @Inject constructor(
    private val apiService: ApiService,
    private val resourceProvider: ResourceProvider,
    private val apiErrorHandler: ApiErrorHandler  // Add injected ApiErrorHandler
) {

    fun getDashboardStats(): Flow<Resource<DashboardStatsResponse>> = flow {
        emit(Resource.Loading())

        try {
            val dashboardResponse = apiService.getDashboardStats()

            if (!dashboardResponse.isSuccessful) {
                val errorMessage = apiErrorHandler.getUserFriendlyError(dashboardResponse)
                emit(Resource.Error(errorMessage))
                return@flow
            }

            val dashboardData = dashboardResponse.body()
            if (dashboardData == null) {
                emit(Resource.Error(resourceProvider.getString(R.string.empty_dashboard_response)))
                return@flow
            }

            emit(Resource.Success(dashboardData))

        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: Exception) {
            emit(Resource.Error(
                resourceProvider.getString(R.string.unexpected_error_occurred_with_message, e.localizedMessage ?: "")
            ))
        }
    }

    fun getRecentActivity(): Flow<Resource<List<RecentActivityResponse>>> = flow {
        emit(Resource.Loading())

        try {
            val response = apiService.getActivityFeed(limit = 20, offset = 0)

            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it.activities))
                } ?: emit(Resource.Error(resourceProvider.getString(R.string.empty_response)))
            } else {
                val errorMessage = apiErrorHandler.getUserFriendlyError(response)
                emit(Resource.Error(errorMessage))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        } catch (e: Exception) {
            emit(Resource.Error(
                resourceProvider.getString(R.string.unexpected_error_occurred_with_message, e.localizedMessage ?: "")
            ))
        }
    }
}