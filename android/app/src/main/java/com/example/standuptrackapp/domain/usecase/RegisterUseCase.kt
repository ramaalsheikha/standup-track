package com.example.standuptrackapp.domain.usecase

import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.AuthResponse
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.utils.Resource
import com.example.standuptrackapp.utils.ResourceProvider
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider  // Add ResourceProvider
) {
    operator fun invoke(
        email: String,
        password: String,
        name: String,
        organizationName: String
    ): Flow<Resource<AuthResponse>> {
        // Clean and validate input
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()
        val cleanName = name.trim()
        val cleanOrgName = organizationName.trim()

        return authRepository.register(
            email = cleanEmail,
            password = cleanPassword,
            name = cleanName,
            organizationName = cleanOrgName
        )
    }

    fun validateRegistration(
        email: String,
        password: String,
        confirmPassword: String,
        name: String,
        organizationName: String
    ): ValidationResult {
        return when {
            email.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.email_cannot_be_empty))
            password.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_cannot_be_empty))
            confirmPassword.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.please_confirm_your_password))
            name.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.name_cannot_be_empty))
            organizationName.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.organization_name_cannot_be_empty))
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                ValidationResult.Error(resourceProvider.getString(R.string.invalid_email_format))
            password.length < 6 ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_min_length))
            password != confirmPassword ->
                ValidationResult.Error(resourceProvider.getString(R.string.passwords_do_not_match))
            name.length < 2 ->
                ValidationResult.Error(resourceProvider.getString(R.string.name_min_length))
            organizationName.length < 2 ->
                ValidationResult.Error(resourceProvider.getString(R.string.organization_name_min_length))
            !isValidPassword(password) ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_must_contain_letters_and_numbers))
            else -> ValidationResult.Success
        }
    }

    private fun isValidPassword(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}