package com.example.standuptrackapp.presentation.reports

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TeamReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _reportsState = MutableLiveData<Resource<List<DailyReportResponse>>>()
    val reportsState: LiveData<Resource<List<DailyReportResponse>>> = _reportsState

    private val _filteredReports = MutableLiveData<List<DailyReportResponse>>()
    val filteredReports: LiveData<List<DailyReportResponse>> = _filteredReports

    private var allReports: List<DailyReportResponse> = emptyList()
    private var currentFilter: ReportFilter = ReportFilter.ALL
    private var currentQuery: String = ""

    init {
        loadAllReports()
    }

    private fun loadAllReports() {
        viewModelScope.launch {
            Log.d("TeamReportsVM", "Loading reports...")

            // TEAM_MEMBER must use /reports/my-team (GET /reports returns 403 for them).
            // OWNER and TEAM_LEAD use /reports directly — /my-team only returns reports
            // for the team this lead personally manages, not the whole organisation.
            val role = userPreferences.userRole.first()?.uppercase() ?: "TEAM_MEMBER"
            Log.d("TeamReportsVM", "Role: $role")

            val reportsFlow = if (role == "OWNER" || role == "TEAM_LEAD") {
                reportRepository.getAllReports()
            } else {
                reportRepository.getMyTeamReports()
            }

            reportsFlow.collect { result ->
                _reportsState.value = result

                when (result) {
                    is Resource.Success -> {
                        allReports = result.data ?: emptyList()
                        applyFilterAndSearch(currentQuery)
                        Log.d("TeamReportsVM", "Loaded ${allReports.size} reports")
                    }
                    is Resource.Error -> {
                        Log.e("TeamReportsVM", "Error: ${result.message}")
                    }
                    is Resource.Loading -> {
                        Log.d("TeamReportsVM", "Loading...")
                    }
                }
            }
        }
    }

    fun searchReports(query: String) {
        currentQuery = query
        applyFilterAndSearch(query)
    }

    fun applyFilter(filter: ReportFilter) {
        currentFilter = filter
        applyFilterAndSearch(currentQuery)
    }

    private fun applyFilterAndSearch(query: String) {
        val today = LocalDate.now()
        val filtered = allReports.filter { report ->
            val reportDate = try {
                LocalDate.parse(report.reportDate)
            } catch (e: Exception) {
                return@filter false
            }
            val dateMatch = when (currentFilter) {
                ReportFilter.ALL   -> true
                ReportFilter.TODAY -> reportDate == today
                ReportFilter.WEEK  -> !reportDate.isBefore(today.minusWeeks(1))
                ReportFilter.MONTH -> !reportDate.isBefore(today.withDayOfMonth(1))
            }
            val searchMatch = query.isBlank() ||
                report.userName.contains(query, ignoreCase = true) ||
                report.reportDate.contains(query, ignoreCase = true) ||
                report.whatDidIDo.contains(query, ignoreCase = true)
            dateMatch && searchMatch
        }
        _filteredReports.value = filtered
    }

    fun refreshReports() {
        loadAllReports()
    }
}
