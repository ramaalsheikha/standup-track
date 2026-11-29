package com.example.standuptrackapp.data.remote.dto

data class VerifyOtpRequest(
    val otpKey: String,
    val otp: String
)