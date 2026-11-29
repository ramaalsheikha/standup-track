package com.standuptrack.app.persistence.tables

import com.standuptrack.app.activity.domain.ActivityType
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object ActivitiesTable : Table("activities") {
    val id = uuid("id").autoGenerate()
    val organizationId = uuid("organization_id").references(OrganizationsTable.id, onDelete = ReferenceOption.CASCADE)
    val userId = uuid("user_id").references(UsersTable.id, onDelete = ReferenceOption.SET_NULL).nullable()
    val activityType = enumerationByName("activity_type", 50, ActivityType::class)
    val description = text("description")
    val metadata = text("metadata").nullable()  // JSON string
    val createdAt = datetime("created_at")

    override val primaryKey = PrimaryKey(id)
}