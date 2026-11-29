package com.example.standuptrackapp.presentation.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.data.repository.HelpRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HelpSupportViewModel @Inject constructor(
    private val helpRepository: HelpRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {

    private val _sendState = MutableLiveData<Resource<String>?>()
    val sendState: LiveData<Resource<String>?> = _sendState

    fun sendSupportMessage(title: String, message: String) {
        viewModelScope.launch {
            helpRepository.sendSupportMessage(title, message)
                .collect { _sendState.value = it }
        }
    }

    fun resetState() {
        _sendState.value = null
    }
}
