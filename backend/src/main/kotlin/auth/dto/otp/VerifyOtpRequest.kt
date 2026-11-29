package com.standuptrack.app.auth.dto.otp

data class VerifyOtpRequest(
    val otpKey: String,
    val otp: String
)