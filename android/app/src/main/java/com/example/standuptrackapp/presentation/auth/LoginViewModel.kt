package com.example.standuptrackapp.presentation.auth

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.AuthResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val application: Application  // Inject Application
) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<AuthResponse>>()
    val loginState: LiveData<Resource<AuthResponse>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authRepository.login(email, password).collect { result ->
                _loginState.value = result
            }
        }
    }

    fun validateInput(email: String, password: String): String? {
        return when {
            email.isBlank() -> application.getString(R.string.email_cannot_be_empty)
            password.isBlank() -> application.getString(R.string.password_cannot_be_empty)
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                application.getString(R.string.invalid_email_format)
            else -> null
        }
    }
}