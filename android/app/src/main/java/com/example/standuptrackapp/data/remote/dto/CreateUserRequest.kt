package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreateUserRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("name") val name: String,
    @SerializedName("role") val role: String,
    @SerializedName("addedBy") val addedBy: String? = null,
    @SerializedName("teamLeadId") val teamLeadId: String? = null,
    @SerializedName("assignedTo") val assignedTo: String? = null
)