package com.example.standuptrackapp.data.remote.dto

data class ResetPasswordRequest(
    val otpKey: String,
    val otp: String,
    val newPassword: String
)