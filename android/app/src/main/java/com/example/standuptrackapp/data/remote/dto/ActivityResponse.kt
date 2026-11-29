package com.example.standuptrackapp.data.remote.dto

data class ActivityResponse(
    val id: String,
    val organizationId: String,
    val userId: String?,
    val userName: String?,
    val activityType: String,
    val description: String,
    val metadata: Map<String, Any>? = null,
    val createdAt: String,
    val timeAgo: String
)