package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName

data class SendCredentialsRequest(
    @SerializedName("recipientEmail") val recipientEmail: String,
    @SerializedName("recipientName") val recipientName: String,
    @SerializedName("temporaryPassword") val temporaryPassword: String
)
