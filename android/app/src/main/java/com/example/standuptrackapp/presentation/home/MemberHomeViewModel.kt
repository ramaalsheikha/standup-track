package com.example.standuptrackapp.presentation.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.remote.dto.UserResponse
import com.example.standuptrackapp.data.repository.DashboardRepository
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.data.repository.UserRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class StreakData(
    val currentDays: Int,
    val goalDays: Int,
    val percentage: Int
)

@HiltViewModel
class MemberHomeViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val dashboardRepository: DashboardRepository,
    private val userRepository: UserRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _streakData = MutableLiveData<StreakData>()
    val streakData: LiveData<StreakData> = _streakData

    private val _productiveHours = MutableLiveData<Double>()
    val productiveHours: LiveData<Double> = _productiveHours

    private val _activityLevel = MutableLiveData<String>()
    val activityLevel: LiveData<String> = _activityLevel

    private val _recentReport = MutableLiveData<DailyReportResponse?>()
    val recentReport: LiveData<DailyReportResponse?> = _recentReport

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _teamOverview = MutableLiveData<Pair<List<UserResponse>, String?>>()
    val teamOverview: LiveData<Pair<List<UserResponse>, String?>> = _teamOverview

    init {
        loadUserStats()
    }

    fun loadUserStats() {
        viewModelScope.launch {
            _loading.value = true
            Log.d("MemberHomeVM", "Loading user stats...")

            // Load user's reports
            reportRepository.getMyReports().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val reports = result.data ?: emptyList()
                        Log.d("MemberHomeVM", "Loaded ${reports.size} reports")

                        // Calculate streak
                        calculateStreak(reports)

                        // Calculate productive hours
                        calculateProductiveHours(reports)

                        // Calculate activity level
                        calculateActivityLevel(reports)

                        // Get most recent report
                        _recentReport.value = reports.maxByOrNull { it.reportDate }

                        _loading.value = false
                    }
                    is Resource.Error -> {
                        Log.e("MemberHomeVM", "Error loading reports: ${result.message}")
                        _loading.value = false

                        // Set default values on error with localized strings
                        _streakData.value = StreakData(0, 7, 0)
                        _productiveHours.value = 0.0
                        _activityLevel.value = resourceProvider.getString(R.string.activity_level_no_data)
                    }
                    is Resource.Loading -> {
                        // Already set loading state
                    }
                }
            }

            // Optionally load streak from API if you have a streak endpoint
            loadStreakFromAPI()
        }
    }

    private fun calculateStreak(reports: List<DailyReportResponse>) {
        try {
            if (reports.isEmpty()) {
                _streakData.value = StreakData(0, 7, 0)
                return
            }

            // Sort reports by date
            val sortedReports = reports.sortedByDescending { it.reportDate }

            // Calculate current streak
            var currentStreak = 0
            val today = LocalDate.now()
            var checkDate = today

            for (report in sortedReports) {
                val reportDate = LocalDate.parse(report.reportDate)

                // Check if report is from checkDate or the day before
                val daysDiff = ChronoUnit.DAYS.between(reportDate, checkDate)

                if (daysDiff == 0L || daysDiff == 1L) {
                    currentStreak++
                    checkDate = reportDate
                } else {
                    break
                }
            }

            val goalDays = 7
            val percentage = ((currentStreak.toDouble() / goalDays) * 100).toInt()

            _streakData.value = StreakData(
                currentDays = currentStreak,
                goalDays = goalDays,
                percentage = percentage.coerceIn(0, 100)
            )

            Log.d("MemberHomeVM", "Streak calculated: $currentStreak days")
        } catch (e: Exception) {
            Log.e("MemberHomeVM", "Error calculating streak", e)
            _streakData.value = StreakData(0, 7, 0)
        }
    }

    private fun calculateProductiveHours(reports: List<DailyReportResponse>) {
        try {
            if (reports.isEmpty()) {
                _productiveHours.value = 0.0
                return
            }

            // Calculate average productive hours from last 7 days
            val today = LocalDate.now()
            val sevenDaysAgo = today.minusDays(7)

            val recentReports = reports.filter { report ->
                try {
                    val reportDate = LocalDate.parse(report.reportDate)
                    reportDate.isAfter(sevenDaysAgo) && !reportDate.isAfter(today)
                } catch (e: Exception) {
                    false
                }
            }

            val totalHours = recentReports.sumOf { it.productiveHours }
            val avgHours = if (recentReports.isNotEmpty()) {
                totalHours / recentReports.size
            } else {
                0.0
            }

            _productiveHours.value = avgHours

            Log.d("MemberHomeVM", "Productive hours: $avgHours")
        } catch (e: Exception) {
            Log.e("MemberHomeVM", "Error calculating productive hours", e)
            _productiveHours.value = 0.0
        }
    }

    private fun calculateActivityLevel(reports: List<DailyReportResponse>) {
        try {
            if (reports.isEmpty()) {
                _activityLevel.value = resourceProvider.getString(R.string.activity_level_not_active)
                return
            }

            // Calculate activity level based on reports in last 7 days
            val today = LocalDate.now()
            val sevenDaysAgo = today.minusDays(7)

            val recentReportsCount = reports.count { report ->
                try {
                    val reportDate = LocalDate.parse(report.reportDate)
                    reportDate.isAfter(sevenDaysAgo) && !reportDate.isAfter(today)
                } catch (e: Exception) {
                    false
                }
            }

            val activityLevel = when (recentReportsCount) {
                7 -> resourceProvider.getString(R.string.activity_level_highly_active)
                in 5..6 -> resourceProvider.getString(R.string.activity_level_very_active)
                in 3..4 -> resourceProvider.getString(R.string.activity_level_active)
                in 1..2 -> resourceProvider.getString(R.string.activity_level_moderately_active)
                else -> resourceProvider.getString(R.string.activity_level_low_activity)
            }

            _activityLevel.value = activityLevel

            Log.d("MemberHomeVM", "Activity level: $activityLevel (${recentReportsCount}/7 reports)")
        } catch (e: Exception) {
            Log.e("MemberHomeVM", "Error calculating activity level", e)
            _activityLevel.value = resourceProvider.getString(R.string.activity_level_unknown)
        }
    }

    private fun loadStreakFromAPI() {
        viewModelScope.launch {
            // If you have a streak API endpoint, call it here
            // dashboardRepository.getUserStreak().collect { result ->
            //     when (result) {
            //         is Resource.Success -> {
            //             result.data?.let { streak ->
            //                 _streakData.value = StreakData(
            //                     currentDays = streak.currentStreak,
            //                     goalDays = streak.longestStreak,
            //                     percentage = ((streak.currentStreak.toDouble() / 7) * 100).toInt()
            //                 )
            //             }
            //         }
            //         else -> { /* Use calculated streak */ }
            //     }
            // }
        }
    }

    fun refreshStats() {
        loadUserStats()
    }

    fun loadTeamOverview(currentUserId: String) {
        viewModelScope.launch {
            userRepository.getUsers().collect { result ->
                if (result is Resource.Success) {
                    val users = result.data ?: emptyList()
                    val me = users.find { it.id == currentUserId }
                    val leadId = me?.teamLeadId
                        ?: if (me?.createdBy != null) {
                            val creator = users.find { it.id == me.createdBy }
                            if (creator?.role?.uppercase() == "TEAM_LEAD") me.createdBy else null
                        } else null
                    _teamOverview.value = Pair(users, leadId)
                }
            }
        }
    }
}