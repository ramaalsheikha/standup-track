package com.standuptrack.app.auth.dto.otp

// Data class for returning OTP info,Used for debugging/testing only
data class OtpInfo(
    val otp: String,
    val otpKey: String
)