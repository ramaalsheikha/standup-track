package com.standuptrack.app.user.repository.impl

import com.standuptrack.app.persistence.tables.UsersTable
import com.standuptrack.app.user.domain.User
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.and
import java.time.LocalDateTime
import java.util.UUID

/**
 * UserRepository Implementation
 * Concrete implementation of UserRepository interface using Exposed ORM
 */
class UserRepositoryImpl : UserRepository {

    override fun create(
        email: String,
        passwordHash: String,
        name: String,
        role: Role,
        organizationId: UUID,
        avatarUrl: String?,
        teamLeadId: UUID?,
        createdBy: UUID?
    ): User = transaction {
        val id = UUID.randomUUID()
        val now = LocalDateTime.now()
        UsersTable.insert {
            it[UsersTable.id] = id
            it[UsersTable.email] = email.lowercase()
            it[UsersTable.passwordHash] = passwordHash
            it[UsersTable.name] = name
            it[UsersTable.role] = role
            it[UsersTable.organizationId] = organizationId
            it[UsersTable.joinedAt] = now
            it[UsersTable.avatarUrl] = avatarUrl
            it[UsersTable.teamLeadId] = teamLeadId
            it[UsersTable.createdBy] = createdBy
        }

        User(id, email.lowercase(), name, passwordHash, role, organizationId, now, avatarUrl, teamLeadId, createdBy)
    }

    override fun findById(id: UUID): User? = transaction {
        UsersTable.selectAll()
            .where { UsersTable.id eq id }
            .singleOrNull()
            ?.let { mapToUser(it) }
    }

    override fun findByEmail(email: String): User? = transaction {
        UsersTable.selectAll()
            .where { UsersTable.email eq email.lowercase() }
            .singleOrNull()
            ?.let { mapToUser(it) }
    }

    override fun findByOrganization(organizationId: UUID): List<User> = transaction {
        UsersTable.selectAll()
            .where { UsersTable.organizationId eq organizationId }
            .map { mapToUser(it) }
    }

    override fun updateRole(userId: UUID, newRole: Role): Boolean = transaction {
        UsersTable.update({ UsersTable.id eq userId }) {
            it[role] = newRole
        } > 0
    }

    override fun updateProfile(userId: UUID, name: String?, avatarUrl: String?): Boolean = transaction {
        UsersTable.update({ UsersTable.id eq userId }) {
            name?.let { newName -> it[UsersTable.name] = newName }
            avatarUrl?.let { url -> it[UsersTable.avatarUrl] = url }
        } > 0
    }

    override fun delete(userId: UUID): Boolean = transaction {
        UsersTable.deleteWhere { id eq userId } > 0
    }

    override fun updatePassword(userId: UUID, newPasswordHash: String): Boolean = transaction {
        UsersTable.update({ UsersTable.id eq userId }) {
            it[passwordHash] = newPasswordHash
        } > 0
    }

    override fun countOwnersByOrganization(organizationId: UUID): Int = transaction {
        UsersTable.selectAll()
            .where {
                (UsersTable.organizationId eq organizationId) and
                    (UsersTable.role eq Role.OWNER)
            }
            .count()
            .toInt()
    }

    override fun updateUser(id: UUID, name: String?, email: String?): Boolean = transaction {
        UsersTable.update({ UsersTable.id eq id }) {
            name?.let { newName -> it[UsersTable.name] = newName }
            email?.let { newEmail -> it[UsersTable.email] = newEmail.lowercase() }
        } > 0
    }

    override fun findByTeamLead(teamLeadId: UUID): List<User> = transaction {
        UsersTable.selectAll()
            .where { UsersTable.teamLeadId eq teamLeadId }
            .map { mapToUser(it) }
    }

    override fun updateTeamLead(userId: UUID, teamLeadId: UUID?): Boolean = transaction {
        UsersTable.update({ UsersTable.id eq userId }) {
            it[UsersTable.teamLeadId] = teamLeadId
        } > 0
    }

    /**
     * Private helper method to map database row to User object
     * @param row ResultRow from Exposed query
     * @return User object
     */
    private fun mapToUser(row: ResultRow) = User(
        id = row[UsersTable.id],
        email = row[UsersTable.email],
        name = row[UsersTable.name],
        passwordHash = row[UsersTable.passwordHash],
        role = row[UsersTable.role],
        organizationId = row[UsersTable.organizationId],
        joinedAt = row[UsersTable.joinedAt],
        avatarUrl = row[UsersTable.avatarUrl],
        teamLeadId = row[UsersTable.teamLeadId],
        createdBy = row[UsersTable.createdBy]
    )
}