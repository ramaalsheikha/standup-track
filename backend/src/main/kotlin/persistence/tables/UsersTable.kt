package com.standuptrack.app.persistence.tables

import com.standuptrack.app.persistence.tables.OrganizationsTable
import com.standuptrack.app.user.domain.Role
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object UsersTable : Table("users") {
    val id = uuid("id").autoGenerate()
    val name = varchar("name", 255)
    val email = varchar("email", 320).uniqueIndex() // store in lowercase
    val passwordHash = text("password_hash")
    val role = enumerationByName("role", 50, Role::class)
    val organizationId = uuid("organization_id").references(OrganizationsTable.id, onDelete = ReferenceOption.CASCADE)
    val joinedAt = datetime("joined_at")
    val avatarUrl = varchar("avatar_url", 1024).nullable()
    val teamLeadId = uuid("team_lead_id").nullable()
    val createdBy = uuid("created_by").nullable()

    override val primaryKey = PrimaryKey(id)
}