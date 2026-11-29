package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName

data class UserStreakResponse(
    @SerializedName("currentStreak") val currentStreak: Int,
    @SerializedName("longestStreak") val longestStreak: Int,
    @SerializedName("totalReports") val totalReports: Int,
    @SerializedName("lastSubmissionDate") val lastSubmissionDate: String?
)