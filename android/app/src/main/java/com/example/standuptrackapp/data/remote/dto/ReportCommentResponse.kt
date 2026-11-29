package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReportCommentResponse(
    @SerializedName("id") val id: String,
    @SerializedName("reportId") val reportId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("userRole") val userRole: String,
    @SerializedName("content") val content: String,
    @SerializedName("createdAt") val createdAt: String
)
