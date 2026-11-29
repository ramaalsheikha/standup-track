package com.example.standuptrackapp.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.data.remote.dto.DashboardStatsResponse
import com.example.standuptrackapp.data.remote.dto.RecentActivityResponse
import com.example.standuptrackapp.data.repository.DashboardRepository
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _statsState = MutableLiveData<Resource<DashboardStatsResponse>>()
    val statsState: LiveData<Resource<DashboardStatsResponse>> = _statsState

    private val _activityState = MutableLiveData<Resource<List<RecentActivityResponse>>>()
    val activityState: LiveData<Resource<List<RecentActivityResponse>>> = _activityState

    init {
        loadDashboardData()
        loadRecentActivity()
    }

    private fun loadStats() {
        viewModelScope.launch {
            dashboardRepository.getDashboardStats().collect { result ->
                _statsState.value = result
            }
        }
    }

    fun loadRecentActivity() {
        viewModelScope.launch {
            dashboardRepository.getRecentActivity().collect { result ->
                _activityState.value = result
            }
        }
    }

    // FIX #1: refreshDashboard reloads both stats and activity
    fun refreshDashboard() {
        loadStats()
        loadRecentActivity()
    }

    private fun loadDashboardData() {
        loadStats()
    }
}