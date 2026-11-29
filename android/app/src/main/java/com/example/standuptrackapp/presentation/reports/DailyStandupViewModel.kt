package com.example.standuptrackapp.presentation.reports

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.DailyReportRequest
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyStandupViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _submitState = MutableLiveData<Resource<DailyReportResponse>>()
    val submitState: LiveData<Resource<DailyReportResponse>> = _submitState

    fun submitReport(
        reportDate: String,
        whatDidIDo: String,
        whatWillIDo: String,
        blockers: String?,
        productiveHours: Double,
        scheduleType: String,
        workLocation: String,
        attendedStandup: String,
        missedReason: String?,
        isAbsent: Boolean = false,
        absentReason: String? = null,
        isPrivate: Boolean = false
    ) {
        viewModelScope.launch {
            // When absent, auto-fill work fields and zero productive hours
            val finalWhatDidIDo  = if (isAbsent) "Absent today" else whatDidIDo
            val finalWhatWillIDo = if (isAbsent) "Absent today" else whatWillIDo
            val finalHours       = if (isAbsent) 0.0 else productiveHours

            val request = DailyReportRequest(
                reportDate      = reportDate,
                whatDidIDo      = finalWhatDidIDo,
                whatWillIDo     = finalWhatWillIDo,
                blockers        = blockers,
                productiveHours = finalHours,
                scheduleType    = scheduleType,
                workLocation    = workLocation,
                attendedStandup = attendedStandup,
                missedReason    = missedReason,
                isAbsent        = isAbsent,
                absentReason    = absentReason,
                isPrivate       = isPrivate
            )

            reportRepository.submitDailyReport(request).collect { result ->
                _submitState.value = result
            }
        }
    }

    fun validateProductiveHours(hours: String): String? {
        return when {
            hours.isBlank() -> resourceProvider.getString(R.string.productive_hours_is_required)
            hours.toDoubleOrNull() == null -> resourceProvider.getString(R.string.please_enter_a_valid_number)
            hours.toDouble() < 0 -> resourceProvider.getString(R.string.hours_cannot_be_negative)
            hours.toDouble() > 24 -> resourceProvider.getString(R.string.hours_cannot_exceed_24)
            else -> null
        }
    }

    fun validateWhatDidIDo(text: String): String? {
        return when {
            text.isBlank() -> resourceProvider.getString(R.string.this_field_is_required)
            text.length < 10 -> resourceProvider.getString(R.string.please_provide_at_least_10_characters)
            text.length > 500 -> resourceProvider.getString(R.string.maximum_500_characters_allowed)
            else -> null
        }
    }

    fun validateWhatWillIDo(text: String): String? {
        return when {
            text.isBlank() -> resourceProvider.getString(R.string.this_field_is_required)
            text.length < 10 -> resourceProvider.getString(R.string.please_provide_at_least_10_characters)
            text.length > 500 -> resourceProvider.getString(R.string.maximum_500_characters_allowed)
            else -> null
        }
    }
}
