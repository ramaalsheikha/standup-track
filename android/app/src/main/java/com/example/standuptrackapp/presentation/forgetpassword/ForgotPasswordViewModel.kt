package com.example.standuptrackapp.presentation.forgetpassword

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.ForgotPasswordResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) : ViewModel() {

    private val _forgotPasswordState = MutableLiveData<Resource<ForgotPasswordResponse>>()
    val forgotPasswordState: LiveData<Resource<ForgotPasswordResponse>> = _forgotPasswordState

    private val _verifyOtpState = MutableLiveData<Resource<String>>()
    val verifyOtpState: LiveData<Resource<String>> = _verifyOtpState

    private val _resetPasswordState = MutableLiveData<Resource<String>>()
    val resetPasswordState: LiveData<Resource<String>> = _resetPasswordState

    // Store OTP key temporarily
    var otpKey: String? = null
        private set

    fun sendResetLink(email: String) {
        viewModelScope.launch {
            authRepository.forgotPassword(email).collect { result ->
                _forgotPasswordState.value = result

                // Store OTP key from response
                if (result is Resource.Success) {
                    result.data?.let { response ->
                        otpKey = response.otpKey
                    }
                }
            }
        }
    }

    fun verifyOtp(otp: String) {
        if (otpKey == null) {
            _verifyOtpState.value = Resource.Error(
                resourceProvider.getString(R.string.no_otp_key_found_please_request_a_new_code)
            )
            return
        }

        viewModelScope.launch {
            authRepository.verifyOtp(otpKey!!, otp).collect { result ->
                _verifyOtpState.value = result
            }
        }
    }

    fun resetPassword(otp: String, newPassword: String) {
        if (otpKey == null) {
            _resetPasswordState.value = Resource.Error(
                resourceProvider.getString(R.string.no_otp_key_found_please_request_a_new_code)
            )
            return
        }

        viewModelScope.launch {
            authRepository.resetPassword(otpKey!!, otp, newPassword).collect { result ->
                _resetPasswordState.value = result
            }
        }
    }

    fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> resourceProvider.getString(R.string.email_cannot_be_empty)
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                resourceProvider.getString(R.string.invalid_email_format)
            else -> null
        }
    }
}