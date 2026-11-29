package com.standuptrack.app.activity.domain

import java.time.LocalDateTime
import java.util.UUID

data class Activity(
    val id: UUID,
    val organizationId: UUID,
    val userId: UUID?,  // Null for system activities
    val activityType: ActivityType,
    val description: String,
    val metadata: String?,  // JSON string for additional data
    val createdAt: LocalDateTime
)