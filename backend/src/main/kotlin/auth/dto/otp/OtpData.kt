package com.standuptrack.app.auth.dto.otp

import java.time.LocalDateTime

data class OtpData(
    val otp: String,
    val email: String,
    val expiresAt: LocalDateTime
)