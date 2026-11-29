package com.example.standuptrackapp.utils

import android.util.Patterns
import com.example.standuptrackapp.R

class ValidationUtils(
    private val resourceProvider: ResourceProvider
) {
    companion object {
        // Name: letters (any language), spaces, and , . @ # &
        // Min 2 chars, Max 70 chars
        private val NAME_PATTERN = Regex("^[\\p{L}\\s,.@#&]{2,70}$")

        fun validateUserName(name: String, resourceProvider: ResourceProvider): String? {
            val trimmed = name.trim()
            return when {
                trimmed.isEmpty() -> resourceProvider.getString(R.string.error_field_required)
                trimmed.length < 2 -> resourceProvider.getString(R.string.error_name_too_short)
                trimmed.length > 70 -> resourceProvider.getString(R.string.error_name_too_long)
                !NAME_PATTERN.matches(trimmed) ->
                    resourceProvider.getString(R.string.error_name_invalid_chars)
                else -> null
            }
        }
    }

    // Email validation
    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.email_cannot_be_empty))
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                ValidationResult.Error(resourceProvider.getString(R.string.invalid_email_format))
            email.length > 100 -> ValidationResult.Error(resourceProvider.getString(R.string.email_too_long))
            else -> ValidationResult.Success
        }
    }

    // Password validation
    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.password_cannot_be_empty))
            password.length < 6 ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_min_length))
            password.length > 50 -> ValidationResult.Error(resourceProvider.getString(R.string.password_too_long))
            !password.any { it.isDigit() } ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_must_contain_number))
            !password.any { it.isLetter() } ->
                ValidationResult.Error(resourceProvider.getString(R.string.password_must_contain_letter))
            else -> ValidationResult.Success
        }
    }

    // Confirm password validation
    fun validateConfirmPassword(password: String, confirmPassword: String): ValidationResult {
        return when {
            confirmPassword.isBlank() ->
                ValidationResult.Error(resourceProvider.getString(R.string.please_confirm_your_password))
            password != confirmPassword ->
                ValidationResult.Error(resourceProvider.getString(R.string.passwords_do_not_match))
            else -> ValidationResult.Success
        }
    }

    // Name validation
    fun validateName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.name_cannot_be_empty))
            name.length < 2 -> ValidationResult.Error(resourceProvider.getString(R.string.name_min_length))
            name.length > 50 -> ValidationResult.Error(resourceProvider.getString(R.string.name_too_long))
            !name.all { it.isLetter() || it.isWhitespace() } ->
                ValidationResult.Error(resourceProvider.getString(R.string.name_letters_only))
            else -> ValidationResult.Success
        }
    }

    // Organization name validation
    fun validateOrganizationName(orgName: String): ValidationResult {
        return when {
            orgName.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.organization_name_cannot_be_empty))
            orgName.length < 2 ->
                ValidationResult.Error(resourceProvider.getString(R.string.organization_name_min_length))
            orgName.length > 100 -> ValidationResult.Error(resourceProvider.getString(R.string.organization_name_too_long))
            else -> ValidationResult.Success
        }
    }

    // OTP validation
    fun validateOTP(otp: String, requiredLength: Int = 5): ValidationResult {
        return when {
            otp.isBlank() -> ValidationResult.Error(resourceProvider.getString(R.string.otp_cannot_be_empty))
            otp.length != requiredLength ->
                ValidationResult.Error(resourceProvider.getString(R.string.otp_length_required, requiredLength))
            !otp.all { it.isDigit() } ->
                ValidationResult.Error(resourceProvider.getString(R.string.otp_digits_only))
            else -> ValidationResult.Success
        }
    }
}

sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}