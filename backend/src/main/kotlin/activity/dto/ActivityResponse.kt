package com.standuptrack.app.activity.dto

import com.standuptrack.app.activity.domain.ActivityType
import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Serializable
data class ActivityResponse(
    val id: String,
    val organizationId: String,
    val userId: String?,
    val userName: String?,
    val activityType: String,
    val description: String,
    val activityKey: String? = null,
    val metadata: Map<String, Any>? = null,
    val createdAt: String,
    val timeAgo: String
) {
    companion object {
        fun from(
            id: UUID,
            organizationId: UUID,
            userId: UUID?,
            userName: String?,
            activityType: ActivityType,
            description: String,
            metadata: Map<String, Any>?,
            createdAt: LocalDateTime
        ): ActivityResponse {
            return ActivityResponse(
                id = id.toString(),
                organizationId = organizationId.toString(),
                userId = userId?.toString(),
                userName = userName,
                activityType = activityType.name,
                description = description,
                activityKey = null,
                metadata = metadata,
                createdAt = createdAt.toString(),
                timeAgo = calculateTimeAgo(createdAt)
            )
        }

         fun calculateTimeAgo(dateTime: LocalDateTime): String {
            val now = LocalDateTime.now()
            val duration = Duration.between(dateTime, now)

            return when {
                duration.toMinutes() < 1 -> "Just now"
                duration.toMinutes() < 60 -> "${duration.toMinutes()} minute${if (duration.toMinutes() == 1L) "" else "s"} ago"
                duration.toHours() < 24 -> "${duration.toHours()} hour${if (duration.toHours() == 1L) "" else "s"} ago"
                duration.toDays() < 7 -> "${duration.toDays()} day${if (duration.toDays() == 1L) "" else "s"} ago"
                duration.toDays() < 30 -> "${duration.toDays() / 7} week${if (duration.toDays() / 7 == 1L) "" else "s"} ago"
                duration.toDays() < 365 -> "${duration.toDays() / 30} month${if (duration.toDays() / 30 == 1L) "" else "s"} ago"
                else -> "${duration.toDays() / 365} year${if (duration.toDays() / 365 == 1L) "" else "s"} ago"
            }
        }
        fun com.standuptrack.app.activity.domain.Activity.toResponse(userName: String?): ActivityResponse {
            return ActivityResponse(
                id = this.id.toString(),
                organizationId = this.organizationId.toString(),
                userId = this.userId?.toString(),
                userName = userName,
                activityType = this.activityType.toString(),
                description = this.description,
                activityKey = null,
                metadata = this.metadata?.let { parseMetadata(it) },
                createdAt = this.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                timeAgo = calculateTimeAgo(this.createdAt)
            )
        }

         fun parseMetadata(metadataJson: String): Map<String, String>? {
            return try {
                // Simple parsing - you can use Jackson or Gson for more complex parsing
                metadataJson.removeSurrounding("{", "}")
                    .split(",")
                    .associate {
                        val (key, value) = it.split(":")
                        key.trim().removeSurrounding("\"") to value.trim().removeSurrounding("\"")
                    }
            } catch (e: Exception) {
                null
            }
    }
  }
}

