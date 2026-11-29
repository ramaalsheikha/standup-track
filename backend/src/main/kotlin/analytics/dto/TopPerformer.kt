package com.standuptrack.app.analytics.dto
import java.util.UUID

data class TopPerformer(
    val userId: UUID,
    val userName: String,
    val metric: String,
    val value: Double
)