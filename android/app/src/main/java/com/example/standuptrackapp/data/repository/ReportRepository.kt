package com.example.standuptrackapp.data.repository

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.remote.dto.DailyReportRequest
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.remote.dto.ReportCommentRequest
import com.example.standuptrackapp.data.remote.dto.ReportCommentResponse
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ReportRepository @Inject constructor(
    private val apiService: ApiService,
    private val resourceProvider: ResourceProvider,
    private val apiErrorHandler: ApiErrorHandler  // Add injected ApiErrorHandler
) {

    fun submitDailyReport(request: DailyReportRequest): Flow<Resource<DailyReportResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.submitDailyReport(request)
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

    /** Role-filtered team reports: TEAM_MEMBER gets their team, OWNER/TEAM_LEAD get all/team */
    fun getMyTeamReports(): Flow<Resource<List<DailyReportResponse>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getMyTeamReports()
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

    fun getAllReports(): Flow<Resource<List<DailyReportResponse>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getAllReports()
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

    fun getMyReports(): Flow<Resource<List<DailyReportResponse>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getMyReports()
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

    fun getReportById(reportId: String): Flow<Resource<DailyReportResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getReportById(reportId)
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

    fun updateProductiveHours(
        reportId: String,
        productiveHours: Double
    ): Flow<Resource<DailyReportResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.updateProductiveHours(
                reportId,
                mapOf("productiveHours" to productiveHours)
            )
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

    fun updateReport(
        reportId: String,
        request: DailyReportRequest
    ): Flow<Resource<DailyReportResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.updateReport(reportId, request)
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

    fun getComments(reportId: String): Flow<Resource<List<ReportCommentResponse>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getComments(reportId)
            if (response.isSuccessful) {
                response.body()?.let { emit(Resource.Success(it)) }
                    ?: emit(Resource.Success(emptyList()))
            } else {
                emit(Resource.Error(apiErrorHandler.getUserFriendlyError(response)))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(resourceProvider.getString(R.string.server_error_try_again_later)))
        } catch (e: IOException) {
            emit(Resource.Error(resourceProvider.getString(R.string.network_error_check_connection)))
        }
    }

    fun addComment(reportId: String, content: String): Flow<Resource<ReportCommentResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.addComment(reportId, ReportCommentRequest(content))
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

    fun deleteReport(reportId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.deleteReport(reportId)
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