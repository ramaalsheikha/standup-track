package com.standuptrack.app.activity.repository

import com.standuptrack.app.activity.domain.Activity
import com.standuptrack.app.activity.domain.ActivityType
import java.util.UUID

interface ActivityRepository {
    fun create(
        organizationId: UUID,
        userId: UUID?,
        activityType: ActivityType,
        description: String,
        metadata: String?
    ): Activity

    fun findById(activityId: UUID): Activity?

    fun findByOrganization(organizationId: UUID, limit: Int, offset: Int): List<Activity>

    fun findByUser(userId: UUID, limit: Int, offset: Int): List<Activity>

    fun countByOrganization(organizationId: UUID): Long

    fun deleteByOrganization(organizationId: UUID): Int

    fun deleteOlderThan(days: Int): Int
}