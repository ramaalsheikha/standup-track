package com.standuptrack.app.auth.dto.request

data class ResetPasswordRequest(
    val otpKey: String,
    val otp: String,
    val newPassword: String
)