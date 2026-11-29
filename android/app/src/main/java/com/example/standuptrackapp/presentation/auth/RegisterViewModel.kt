package com.example.standuptrackapp.presentation.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.AuthResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) : ViewModel() {

    private val _registerState = MutableLiveData<Resource<AuthResponse>>()
    val registerState: LiveData<Resource<AuthResponse>> = _registerState

    fun register(email: String, password: String, name: String, organizationName: String) {
        Log.d("RegisterViewModel", "Starting registration for $email")
        viewModelScope.launch {
            authRepository.register(email, password, name, organizationName)
                .catch { e ->
                    Log.e("RegisterViewModel", "Flow error: ${e.message}", e)
                    _registerState.value = Resource.Error(
                        e.message ?: resourceProvider.getString(R.string.flow_error_occurred)
                    )
                }
                .collect { result ->
                    Log.d("RegisterViewModel", "Collected result: $result")
                    _registerState.value = result
                }
        }
    }

    fun validateInput(
        email: String,
        password: String,
        name: String,
        organizationName: String
    ): String? {
        return when {
            name.isBlank() -> resourceProvider.getString(R.string.name_cannot_be_empty)
            organizationName.isBlank() -> resourceProvider.getString(R.string.organization_name_cannot_be_empty)
            email.isBlank() -> resourceProvider.getString(R.string.email_cannot_be_empty)
            password.isBlank() -> resourceProvider.getString(R.string.password_cannot_be_empty)
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                resourceProvider.getString(R.string.invalid_email_format)
            password.length < 6 -> resourceProvider.getString(R.string.password_min_length)
            else -> null
        }
    }
}