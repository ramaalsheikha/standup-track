package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ForgotPasswordResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("otpKey")
    val otpKey: String,

    @SerializedName("otp")
    val otp: String? = null // For testing/development only, remove in production
)