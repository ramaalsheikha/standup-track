package com.example.standuptrackapp.presentation.reports

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MyReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _reportsState = MutableLiveData<Resource<List<DailyReportResponse>>>()
    val reportsState: LiveData<Resource<List<DailyReportResponse>>> = _reportsState

    private val _filteredReports = MutableLiveData<List<DailyReportResponse>>()
    val filteredReports: LiveData<List<DailyReportResponse>> = _filteredReports

    private var allReports: List<DailyReportResponse> = emptyList()
    private var currentFilter: ReportFilter = ReportFilter.ALL
    private var currentQuery: String = ""

    init {
        loadMyReports()
    }

    private fun loadMyReports() {
        viewModelScope.launch {
            Log.d("MyReportsViewModel", "Loading my reports...")

            reportRepository.getMyReports().collect { result ->
                _reportsState.value = result

                when (result) {
                    is Resource.Success -> {
                        allReports = result.data ?: emptyList()
                        applyFilterAndSearch(currentQuery)
                        Log.d("MyReportsViewModel", "Loaded ${allReports.size} reports")
                    }
                    is Resource.Error -> {
                        Log.e("MyReportsViewModel", "Error: ${result.message}")
                    }
                    is Resource.Loading -> {
                        Log.d("MyReportsViewModel", "Loading...")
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
                ReportFilter.ALL -> true
                ReportFilter.TODAY -> reportDate == today
                ReportFilter.WEEK -> !reportDate.isBefore(today.minusWeeks(1))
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
        loadMyReports()
    }
}