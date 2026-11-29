package com.example.standuptrackapp.presentation.reports

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.DailyReportRequest
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.remote.dto.ReportCommentResponse
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportDetailsViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _reportState = MutableLiveData<Resource<DailyReportResponse>>()
    val reportState: LiveData<Resource<DailyReportResponse>> = _reportState

    private val _updateHoursState = MutableLiveData<Resource<DailyReportResponse>>()
    val updateHoursState: LiveData<Resource<DailyReportResponse>> = _updateHoursState

    private val _updateReportState = MutableLiveData<Resource<DailyReportResponse>>()
    val updateReportState: LiveData<Resource<DailyReportResponse>> = _updateReportState

    private val _deleteState = MutableLiveData<Resource<Unit>>()
    val deleteState: LiveData<Resource<Unit>> = _deleteState

    private val _commentsState = MutableLiveData<Resource<List<ReportCommentResponse>>>()
    val commentsState: LiveData<Resource<List<ReportCommentResponse>>> = _commentsState

    private val _addCommentState = MutableLiveData<Resource<ReportCommentResponse>>()
    val addCommentState: LiveData<Resource<ReportCommentResponse>> = _addCommentState

    fun loadReportDetails(reportId: String) {
        viewModelScope.launch {
            reportRepository.getReportById(reportId).collect { result: Resource<DailyReportResponse> ->
                _reportState.value = result
            }
        }
    }

    fun loadComments(reportId: String) {
        viewModelScope.launch {
            reportRepository.getComments(reportId).collect { result ->
                _commentsState.value = result
            }
        }
    }

    fun addComment(reportId: String, content: String) {
        viewModelScope.launch {
            reportRepository.addComment(reportId, content).collect { result ->
                _addCommentState.value = result
                // Reload comments after successful submission
                if (result is Resource.Success) {
                    loadComments(reportId)
                }
            }
        }
    }

    fun updateProductiveHours(reportId: String, hours: Double) {
        viewModelScope.launch {
            reportRepository.updateProductiveHours(reportId, hours)
                .collect { result: Resource<DailyReportResponse> ->
                    _updateHoursState.value = result
                    if (result is Resource.Success) {
                        loadReportDetails(reportId)
                    }
                }
        }
    }

    fun updateReport(reportId: String, request: DailyReportRequest) {
        viewModelScope.launch {
            reportRepository.updateReport(reportId, request)
                .collect { result: Resource<DailyReportResponse> ->
                    _updateReportState.value = result
                }
        }
    }

    fun deleteReport(reportId: String) {
        viewModelScope.launch {
            reportRepository.deleteReport(reportId).collect { result: Resource<Unit> ->
                _deleteState.value = result
            }
        }
    }

    fun validateHours(hours: String): String? = when {
        hours.isBlank() -> resourceProvider.getString(R.string.hours_is_required)
        hours.toDoubleOrNull() == null -> resourceProvider.getString(R.string.please_enter_a_valid_number)
        hours.toDouble() < 0 -> resourceProvider.getString(R.string.hours_cannot_be_negative)
        hours.toDouble() > 24 -> resourceProvider.getString(R.string.hours_cannot_exceed_24)
        else -> null
    }
}
