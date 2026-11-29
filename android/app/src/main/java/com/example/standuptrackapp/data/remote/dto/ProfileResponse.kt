package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String,
    @SerializedName("role") val role: String,
    @SerializedName("organizationId") val organizationId: String,
    @SerializedName("avatarUrl") val avatarUrl: String?
)