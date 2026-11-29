package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName
data class RecentActivityResponse(
    @SerializedName("id") val id: String,
    @SerializedName("organizationId") val organizationId: String,
    @SerializedName("userId") val userId: String?,
    @SerializedName("userName") val userName: String?,
    @SerializedName("activityType") val activityType: String,
    @SerializedName("description") val description: String,
    @SerializedName("activityKey") val activityKey: String?,
    @SerializedName("metadata") val metadata: Map<String, String>? = null,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("timeAgo") val timeAgo: String
)