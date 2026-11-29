package com.standuptrack.app.user.repository

import com.standuptrack.app.user.domain.User
import com.standuptrack.app.user.domain.Role
import java.util.UUID

interface UserRepository {
    fun create(
        email: String,
        passwordHash: String,
        name: String,
        role: Role,
        organizationId: UUID,
        avatarUrl: String? = null,
        teamLeadId: UUID? = null,
        createdBy: UUID? = null
    ): User

    fun findById(id: UUID): User?

    fun findByEmail(email: String): User?

    fun findByOrganization(organizationId: UUID): List<User>

    fun updateRole(userId: UUID, newRole: Role): Boolean

    fun updateProfile(userId: UUID, name: String?, avatarUrl: String?): Boolean

    fun delete(userId: UUID): Boolean

    fun updatePassword(userId: UUID, newPasswordHash: String): Boolean

    fun countOwnersByOrganization(organizationId: UUID): Int

    fun updateUser(id: UUID, name: String?, email: String?): Boolean

    fun findByTeamLead(teamLeadId: UUID): List<User>

    fun updateTeamLead(userId: UUID, teamLeadId: UUID?): Boolean
}