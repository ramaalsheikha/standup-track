package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName
data class DailyBreakdown(
    @SerializedName("date") val date: String,
    @SerializedName("reportCount") val reportCount: Int,
    @SerializedName("productiveHours") val productiveHours: Double
)