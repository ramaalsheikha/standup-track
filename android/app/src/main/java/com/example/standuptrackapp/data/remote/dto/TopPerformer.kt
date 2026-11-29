package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName
data class TopPerformer(
    @SerializedName("userId") val userId: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("reportCount") val reportCount: Int,
    @SerializedName("totalProductiveHours") val totalProductiveHours: Double
)