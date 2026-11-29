package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName


data class RegisterRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("name") val name: String,
    @SerializedName("organizationName") val organizationName: String
)
