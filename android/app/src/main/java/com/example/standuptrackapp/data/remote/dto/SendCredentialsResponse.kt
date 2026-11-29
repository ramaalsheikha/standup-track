package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName

data class SendCredentialsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)
