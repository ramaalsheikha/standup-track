package com.standuptrack.app.activity.repository.impl

import com.standuptrack.app.activity.domain.Activity
import com.standuptrack.app.activity.domain.ActivityType
import com.standuptrack.app.activity.repository.ActivityRepository
import com.standuptrack.app.persistence.tables.ActivitiesTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class ActivityRepositoryImpl : ActivityRepository {

    override fun create(
        organizationId: UUID,
        userId: UUID?,
        activityType: ActivityType,
        description: String,
        metadata: String?
    ): Activity = transaction {
        val id = UUID.randomUUID()
        val now = LocalDateTime.now()

        ActivitiesTable.insert {
            it[ActivitiesTable.id] = id
            it[ActivitiesTable.organizationId] = organizationId
            it[ActivitiesTable.userId] = userId
            it[ActivitiesTable.activityType] = activityType
            it[ActivitiesTable.description] = description
            it[ActivitiesTable.metadata] = metadata
            it[createdAt] = now
        }

        Activity(
            id = id,
            organizationId = organizationId,
            userId = userId,
            activityType = activityType,
            description = description,
            metadata = metadata,
            createdAt = now
        )
    }

    override fun findById(activityId: UUID): Activity? = transaction {
        ActivitiesTable.selectAll()
            .where { ActivitiesTable.id eq activityId }
            .singleOrNull()
            ?.let { mapToActivity(it) }
    }

    override fun findByOrganization(organizationId: UUID, limit: Int, offset: Int): List<Activity> = transaction {
        ActivitiesTable.selectAll()
            .where { ActivitiesTable.organizationId eq organizationId }
            .orderBy(ActivitiesTable.createdAt, SortOrder.DESC)
            .limit(limit, offset.toLong())
            .map { mapToActivity(it) }
    }

    override fun findByUser(userId: UUID, limit: Int, offset: Int): List<Activity> = transaction {
        ActivitiesTable.selectAll()
            .where { ActivitiesTable.userId eq userId }
            .orderBy(ActivitiesTable.createdAt, SortOrder.DESC)
            .limit(limit, offset.toLong())
            .map { mapToActivity(it) }
    }

    override fun countByOrganization(organizationId: UUID): Long = transaction {
        ActivitiesTable.selectAll()
            .where { ActivitiesTable.organizationId eq organizationId }
            .count()
    }

    override fun deleteByOrganization(organizationId: UUID): Int = transaction {
        ActivitiesTable.deleteWhere { ActivitiesTable.organizationId eq organizationId }
    }

    override fun deleteOlderThan(days: Int): Int = transaction {
        val cutoffDate = LocalDateTime.now().minusDays(days.toLong())
        ActivitiesTable.deleteWhere {
            createdAt less cutoffDate
        }
    }

    private fun mapToActivity(row: ResultRow) = Activity(
        id = row[ActivitiesTable.id],
        organizationId = row[ActivitiesTable.organizationId],
        userId = row[ActivitiesTable.userId],
        activityType = row[ActivitiesTable.activityType],
        description = row[ActivitiesTable.description],
        metadata = row[ActivitiesTable.metadata],
        createdAt = row[ActivitiesTable.createdAt]
    )
}