package com.example.standuptrackapp.domain.model

data class RecentActivity(
    val id: String,
    val title: String,
    val activityKey: String? = null,
    val timeAgo: String,
    val type: ActivityType
)

