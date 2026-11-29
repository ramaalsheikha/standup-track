package com.example.standuptrackapp.domain.usecase

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.AuthResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) {
    operator fun invoke(email: String, password: String): Flow<Resource<AuthResponse>> {
        // Add additional business logic here if needed
        // For example: email validation, logging, analytics

        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()

        return authRepository.login(cleanEmail, cleanPassword)
    }

    fun validateCredentials(email: String, password: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.email_cannot_be_empty))
            password.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.password_cannot_be_empty))
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                ValidationResult.Error(resourceProvider.getString(R.string.invalid_email_format))
            password.length < 6 ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_min_length))
            else -> ValidationResult.Success
        }
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}