package com.standuptrack.app.activity.dto

data class ActivityFeedResponse(
    val activities: List<ActivityResponse>,
    val total: Int,
    val hasMore: Boolean
)










