package com.standuptrack.app.activity.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.standuptrack.app.activity.domain.ActivityType
import com.standuptrack.app.activity.dto.ActivityFeedResponse
import com.standuptrack.app.activity.dto.ActivityResponse
import com.standuptrack.app.activity.dto.ActivityResponse.Companion.calculateTimeAgo
import com.standuptrack.app.activity.repository.ActivityRepository
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import java.time.format.DateTimeFormatter
import java.util.UUID

class ActivityService(
    private val activityRepository: ActivityRepository,
    private val userRepository: UserRepository
) {
    private val objectMapper = jacksonObjectMapper()

    /**
     * Log an activity
     */
    fun logActivity(
        organizationId: UUID,
        userId: UUID?,
        activityType: ActivityType,
        description: String,
        metadata: Map<String, Any>? = null
    ): Result<Unit> {
        return try {
            val metadataJson = metadata?.let { objectMapper.writeValueAsString(it) }

            activityRepository.create(
                organizationId = organizationId,
                userId = userId,
                activityType = activityType,
                description = description,
                metadata = metadataJson
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get activity feed for organization
     */
    fun getActivityFeed(
        organizationId: UUID,
        userRole: Role,
        limit: Int = 50,
        offset: Int = 0
    ): Result<ActivityFeedResponse> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view activity feed"))
            }

            val activities = activityRepository.findByOrganization(organizationId, limit, offset)
            val total = activityRepository.countByOrganization(organizationId)

            val responses = activities.map { activity ->
                val user = activity.userId?.let { userRepository.findById(it) }
                val metadata = activity.metadata?.let { parseMetadataToMap(it) }

                ActivityResponse(
                    id = activity.id.toString(),
                    organizationId = activity.organizationId.toString(),
                    userId = activity.userId?.toString(),
                    userName = user?.name,
                    activityType = activity.activityType.toString(),
                    description = activity.description,
                    activityKey = mapActivityKey(activity.activityType),
                    metadata = metadata,
                    createdAt = activity.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    timeAgo = calculateTimeAgo(activity.createdAt)
                )
            }

            Result.success(
                ActivityFeedResponse(
                    activities = responses,
                    total = total.toInt(),
                    hasMore = (offset + limit) < total
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get user's own activities
     */
    fun getUserActivities(
        userId: UUID,
        limit: Int = 50,
        offset: Int = 0
    ): List<ActivityResponse> {
        val activities = activityRepository.findByUser(userId, limit, offset)
        val user = userRepository.findById(userId)

        return activities.map { activity ->
            val metadata = activity.metadata?.let { parseMetadataToMap(it) }

            ActivityResponse(
                id = activity.id.toString(),
                organizationId = activity.organizationId.toString(),
                userId = activity.userId?.toString(),
                userName = user?.name,
                activityType = activity.activityType.toString(),
                description = activity.description,
                activityKey = mapActivityKey(activity.activityType),
                metadata = metadata,
                createdAt = activity.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                timeAgo = calculateTimeAgo(activity.createdAt)
            )
        }
    }

    /**
     * Parse JSON metadata string to Map<String, String>
     */
    private fun parseMetadataToMap(metadataJson: String): Map<String, String>? {
        return try {
            objectMapper.readValue(metadataJson, Map::class.java)
                ?.mapValues { it.value.toString() }
                ?.filterKeys { it is String }
                ?.mapKeys { it.key.toString() }
        } catch (e: Exception) {
            null
        }
    }

    private fun mapActivityKey(activityType: ActivityType): String {
        return when (activityType) {
            ActivityType.TEAM_LEAD_ADDED -> "activity_team_lead_added"
            ActivityType.REPORT_SUBMITTED -> "activity_report_submitted"
            ActivityType.ORGANIZATION_JOINED -> "activity_org_joined"
            ActivityType.PROFILE_UPDATED -> "activity_profile_updated"
            ActivityType.TRAINEE_ADDED -> "activity_trainee_added"
            ActivityType.USER_ADDED -> "activity_user_added"
            ActivityType.USER_DELETED -> "activity_user_deleted"
            ActivityType.USER_ROLE_CHANGED -> "activity_role_changed"
            ActivityType.REPORT_UPDATED -> "activity_report_updated"
            else -> "activity_profile_updated"
        }
    }

    /**
     * Clean up old activities (for scheduled maintenance)
     */
    fun cleanupOldActivities(days: Int = 90): Int {
        return activityRepository.deleteOlderThan(days)
    }
}