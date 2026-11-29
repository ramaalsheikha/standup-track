package com.example.standuptrackapp.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.data.remote.dto.RecentActivityResponse
import com.example.standuptrackapp.data.repository.DashboardRepository
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecentActivityViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _activityState = MutableLiveData<Resource<List<RecentActivityResponse>>>()
    val activityState: LiveData<Resource<List<RecentActivityResponse>>> = _activityState

    init {
        loadRecentActivity()
    }

    fun loadRecentActivity() {
        viewModelScope.launch {
            dashboardRepository.getRecentActivity().collect { result ->
                _activityState.value = result
            }
        }
    }

    fun refreshActivity() {
        loadRecentActivity()
    }
}