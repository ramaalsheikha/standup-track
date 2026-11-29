package com.standuptrack.app.user.service

import com.standuptrack.app.activity.domain.ActivityType
import com.standuptrack.app.activity.service.ActivityService
import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.report.repository.DailyReportRepository
import com.standuptrack.app.security.PasswordHasher
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.domain.User
import com.standuptrack.app.user.dto.CreateUserRequest
import com.standuptrack.app.user.dto.UserResponse
import com.standuptrack.app.user.repository.UserRepository
import com.standuptrack.app.activity.repository.ActivityRepository
import java.util.UUID

class UserService(
    private val userRepository: UserRepository,
    private val organizationRepository: OrganizationRepository,
    private val activityService: ActivityService,
    private val dailyReportRepository: DailyReportRepository,
    private val activityRepository: ActivityRepository
) {

    fun countOwnersByOrg(orgId: UUID): Int = userRepository.countOwnersByOrganization(orgId)

    fun createUser(request: CreateUserRequest, organizationId: UUID, actorUserId: UUID? = null): Result<UserResponse> {
        return try {
            if (userRepository.findByEmail(request.email) != null) {
                return Result.failure(Exception("Email already exists"))
            }
            val passwordHash = PasswordHasher.hash(request.password)
            TestPasswordStore.store(request.email, request.password)
            val user = userRepository.create(
                email          = request.email,
                passwordHash   = passwordHash,
                name           = request.name,
                role           = request.role,
                organizationId = organizationId,
                teamLeadId     = request.teamLeadId,
                createdBy      = actorUserId
            )
            val activityType = when (request.role) {
                Role.TEAM_LEAD   -> ActivityType.TEAM_LEAD_ADDED
                Role.TEAM_MEMBER -> ActivityType.TRAINEE_ADDED
                Role.OWNER       -> ActivityType.USER_ADDED
            }
            val actorName = actorUserId?.let { userRepository.findById(it)?.name } ?: user.name
            val description = when (request.role) {
                Role.TEAM_LEAD   -> "$actorName added ${user.name} as Team Lead"
                Role.TEAM_MEMBER -> "$actorName added ${user.name} as Team Member"
                Role.OWNER       -> "$actorName added ${user.name} as Owner"
            }
            activityService.logActivity(
                organizationId = organizationId,
                userId         = actorUserId ?: user.id,
                activityType   = activityType,
                description    = description,
                metadata       = mapOf(
                    "userId"    to user.id.toString(),
                    "userName"  to user.name,
                    "actorName" to actorName,
                    "userEmail" to user.email,
                    "role"      to user.role.name
                )
            )
            TestPasswordStore.printAll()
            Result.success(user.toResponse())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listUsers(organizationId: UUID): List<UserResponse> {
        val users = userRepository.findByOrganization(organizationId)
        val nameById = users.associate { it.id to it.name }
        return users.map { it.toResponse(nameById) }
    }

    fun getUser(userId: UUID): Result<UserResponse> {
        val user = userRepository.findById(userId)
            ?: return Result.failure(Exception("User not found"))
        return Result.success(user.toResponse())
    }

    fun updateRole(userId: UUID, newRole: Role, actorUserId: UUID): Result<Unit> {
        return try {
            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))
            val actorName = userRepository.findById(actorUserId)?.name ?: "A user"
            if (userRepository.updateRole(userId, newRole)) {
                activityService.logActivity(
                    organizationId = user.organizationId,
                    userId         = actorUserId,
                    activityType   = ActivityType.USER_ROLE_CHANGED,
                    description    = "${user.name}'s role was changed by $actorName",
                    metadata       = mapOf(
                        "userId"  to userId.toString(),
                        "userName" to user.name,
                        "actorName" to actorName,
                        "oldRole" to user.role.name,
                        "newRole" to newRole.name
                    )
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteAccount(userId: UUID, isOwnerDeletingSelf: Boolean, actorUserId: UUID? = null): Result<String> {
        return try {
            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))
            if (isOwnerDeletingSelf && user.role == Role.OWNER) {
                val ownerCount = userRepository.countOwnersByOrganization(user.organizationId)
                if (ownerCount < 2) {
                    return Result.failure(
                        Exception("Cannot delete your account. Please assign another Owner first.")
                    )
                }
            }
            val deleted = userRepository.delete(userId)
            if (!deleted) return Result.failure(Exception("Failed to delete user"))
            val actorName = actorUserId?.let { userRepository.findById(it)?.name } ?: user.name
            activityService.logActivity(
                organizationId = user.organizationId,
                userId         = actorUserId,
                activityType   = ActivityType.USER_DELETED,
                description    = "$actorName removed ${user.name}",
                metadata       = mapOf(
                    "userName" to user.name,
                    "actorName" to actorName,
                    "userEmail" to user.email,
                    "role" to user.role.name
                )
            )
            Result.success("Account deleted successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun updateUserInfo(userId: UUID, name: String?, email: String?, actorUserId: UUID): Result<UserResponse> {
        return try {
            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))
            if (userRepository.updateUser(userId, name, email)) {
                getUser(userId)
            } else {
                Result.failure(Exception("Failed to update user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resetUserPassword(userId: UUID, newPassword: String, actorUserId: UUID): Result<Unit> {
        return try {
            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))
            val hash = PasswordHasher.hash(newPassword)
            if (userRepository.updatePassword(userId, hash)) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to reset password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserById(userId: UUID, requesterId: UUID): Result<UserResponse> {
        return try {
            val user      = userRepository.findById(userId)      ?: return Result.failure(Exception("User not found"))
            val requester = userRepository.findById(requesterId) ?: return Result.failure(Exception("Requester not found"))
            if (user.organizationId != requester.organizationId) return Result.failure(Exception("Unauthorized"))
            Result.success(user.toResponse())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun updateTeamLead(userId: UUID, teamLeadId: UUID?): Result<Unit> {
        return try {
            if (!userRepository.updateTeamLead(userId, teamLeadId)) {
                Result.failure(Exception("User not found"))
            } else {
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun User.toResponse(nameById: Map<UUID, String> = emptyMap()) = UserResponse(
        id             = id,
        email          = email,
        name           = name,
        role           = role,
        organizationId = organizationId,
        avatarUrl      = avatarUrl,
        joinedAt       = joinedAt,
        teamLeadId     = teamLeadId,
        createdBy      = createdBy,
        createdByName  = createdBy?.let { nameById[it] ?: userRepository.findById(it)?.name }
    )
}