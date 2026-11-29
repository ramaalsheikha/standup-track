package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName
data class ActivityFeedResponse(
    @SerializedName("activities") val activities: List<RecentActivityResponse>,
    @SerializedName("total") val total: Int,
    @SerializedName("hasMore") val hasMore: Boolean
)