package com.standuptrack.app.user.routes

import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.security.model.AuthUserPrincipal
import com.standuptrack.app.user.dto.CreateUserRequest
import com.standuptrack.app.user.dto.UpdateRoleRequest
import com.standuptrack.app.user.service.UserService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.userRoutes(userService: UserService) {
    authenticate("auth-jwt") {
        route("/users") {

            // Create new user (OWNER and TEAM_LEAD only)
            post {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER and TEAM_LEAD can create users")
                        )
                        return@post
                    }
                    val request = call.receive<CreateUserRequest>()
                    if (principal.role == Role.TEAM_LEAD && request.role == Role.OWNER) {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER can create another OWNER")
                        )
                    }
                    userService.createUser(request, principal.organizationId, principal.userId)
                        .onSuccess { user -> call.respond(HttpStatusCode.Created, user) }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.BadRequest,
                                mapOf("error" to (error.message ?: "Failed to create user"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
                }
            }

            // List all users in organisation
            get {
                val principal = call.principal<AuthUserPrincipal>()!!
                val users = userService.listUsers(principal.organizationId)
                call.respond(HttpStatusCode.OK, users)
            }

            // Get specific user
            get("{id}") {
                val principal = call.principal<AuthUserPrincipal>()!!
                val userId = call.parameters["id"]?.let {
                    try { UUID.fromString(it) } catch (e: Exception) { null }
                }
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
                    return@get
                }
                userService.getUser(userId)
                    .onSuccess { user ->
                        if (user.organizationId != principal.organizationId) {
                            call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Access denied"))
                            return@onSuccess
                        }
                        call.respond(HttpStatusCode.OK, user)
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to (error.message ?: "User not found"))
                        )
                    }
            }

            /**
             * Update user info (name, email)
             * OWNER and TEAM_LEAD only.
             */
            put("{id}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        return@put call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER and TEAM_LEAD can edit users")
                        )
                    }
                    val userId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    } ?: return@put call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

                    val body = call.receive<Map<String, String>>()
                    val name  = body["name"]?.trim()
                    val email = body["email"]?.trim()

                    userService.updateUserInfo(userId, name, email, principal.userId)
                        .onSuccess { user -> call.respond(HttpStatusCode.OK, user) }
                        .onFailure { error ->
                            call.respond(HttpStatusCode.BadRequest, mapOf("error" to (error.message ?: "Failed to update user")))
                        }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
                }
            }

            /**
             * Reset a user's password (OWNER and TEAM_LEAD only).
             */
            post("{id}/reset-password") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        return@post call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER and TEAM_LEAD can reset passwords")
                        )
                    }
                    val userId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    } ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

                    val body = call.receive<Map<String, String>>()
                    val newPassword = body["newPassword"] ?: body["password"] ?: ""
                    if (newPassword.length < 6) {
                        return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Password must be at least 6 characters"))
                    }

                    userService.resetUserPassword(userId, newPassword, principal.userId)
                        .onSuccess { call.respond(HttpStatusCode.OK, mapOf("message" to "Password reset successfully")) }
                        .onFailure { error ->
                            call.respond(HttpStatusCode.BadRequest, mapOf("error" to (error.message ?: "Failed to reset password")))
                        }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
                }
            }

            /**
             * Update user role
             *
             * Permission matrix:
             *   OWNER     → can change role of TEAM_LEAD and TEAM_MEMBER (not another OWNER)
             *   TEAM_LEAD → can change role of TEAM_LEAD and TEAM_MEMBER (not OWNER)
             *   TEAM_MEMBER → forbidden
             */
            put("{id}/role") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER and TEAM_LEAD can change user roles")
                        )
                        return@put
                    }
                    val userId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    } ?: return@put call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid user ID")
                    )

                    val targetUserResult = userService.getUser(userId)
                    if (targetUserResult.isFailure) {
                        return@put call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "User not found")
                        )
                    }
                    val targetUser = targetUserResult.getOrThrow()

                    // Must be in the same organisation
                    if (targetUser.organizationId != principal.organizationId) {
                        return@put call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Cannot modify a user from a different organisation")
                        )
                    }

                    val request = call.receive<UpdateRoleRequest>()

                    // Enforce max 2 owners in org
                    if (request.role == Role.OWNER) {
                        val ownerCount = userService.countOwnersByOrg(principal.organizationId)
                        if (ownerCount >= 2) {
                            return@put call.respond(
                                HttpStatusCode.Forbidden,
                                mapOf("error" to "Organisation already has 2 Owners. Remove an Owner first.")
                            )
                        }
                    }

                    if (principal.role == Role.TEAM_LEAD && request.role == Role.OWNER) {
                        return@put call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER can assign OWNER role")
                        )
                    }

                    userService.updateRole(userId, request.role, principal.userId)
                        .onSuccess {
                            call.respond(HttpStatusCode.OK, mapOf("message" to "Role updated successfully"))
                        }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.BadRequest,
                                mapOf("error" to (error.message ?: "Failed to update role"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
                }
            }

            /**
             * Delete user
             *
             * Permission matrix:
             *   OWNER     → can delete TEAM_LEAD and TEAM_MEMBER (not another OWNER)
             *   TEAM_LEAD → can delete TEAM_LEAD and TEAM_MEMBER (not OWNER)
             *   TEAM_MEMBER → forbidden
             */
            delete("{id}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    // Only OWNER or TEAM_LEAD can delete users
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER or TEAM_LEAD can remove users")
                        )
                    }

                    val idParam = call.parameters["id"]
                        ?: return@delete call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "User ID is required")
                        )

                    val userId = try {
                        UUID.fromString(idParam)
                    } catch (e: IllegalArgumentException) {
                        return@delete call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid user ID format")
                        )
                    }

                    val targetUserResult = userService.getUser(userId)
                    if (targetUserResult.isFailure) {
                        return@delete call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "User not found")
                        )
                    }
                    val targetUser = targetUserResult.getOrThrow()

                    // Must be in the same organisation
                    if (targetUser.organizationId != principal.organizationId) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Cannot delete a user from a different organisation")
                        )
                    }

                    // Only OWNER can remove an OWNER
                    if (targetUser.role == Role.OWNER && principal.role != Role.OWNER) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER can remove another OWNER")
                        )
                    }

                    val isOwnerDeletingSelf = (principal.userId == userId && principal.role == Role.OWNER)
                    if (isOwnerDeletingSelf) {
                        val ownerCount = userService.countOwnersByOrg(principal.organizationId)
                        if (ownerCount < 2) {
                            return@delete call.respond(
                                HttpStatusCode.Forbidden,
                                mapOf("error" to "Cannot delete your account. Please assign another Owner first.")
                            )
                        }
                    }
                    userService.deleteAccount(userId, isOwnerDeletingSelf, principal.userId)
                        .onSuccess { message ->
                            call.respond(HttpStatusCode.OK, mapOf("message" to message))
                        }
                        .onFailure { error ->
                            if (error.message?.contains("Please assign another Owner first.") == true) {
                                return@onFailure call.respond(
                                    HttpStatusCode.Forbidden,
                                    mapOf("error" to error.message)
                                )
                            }
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to (error.message ?: "Failed to delete account"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to delete account")
                    )
                }
            }

            /**
             * Remove another OWNER.
             * Only OWNER can perform this operation and cannot remove themselves.
             */
            delete("{id}/owner") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER can remove another OWNER")
                        )
                    }

                    val userId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    } ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid user ID")
                    )

                    if (principal.userId == userId) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "You cannot remove your own OWNER account from this flow")
                        )
                    }

                    val targetUserResult = userService.getUser(userId)
                    if (targetUserResult.isFailure) {
                        return@delete call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "User not found")
                        )
                    }
                    val targetUser = targetUserResult.getOrThrow()
                    if (targetUser.organizationId != principal.organizationId) {
                        return@delete call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Cannot remove OWNER from a different organisation")
                        )
                    }
                    if (targetUser.role != Role.OWNER) {
                        return@delete call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Target user is not an OWNER")
                        )
                    }

                    userService.deleteAccount(userId, isOwnerDeletingSelf = false, actorUserId = principal.userId)
                        .onSuccess {
                            call.respond(HttpStatusCode.OK, mapOf("message" to "Owner removed successfully"))
                        }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to (error.message ?: "Failed to remove owner"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to remove owner")
                    )
                }
            }

            put("{id}/team-lead") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        return@put call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to "Only OWNER and TEAM_LEAD can assign team leads")
                        )
                    }
                    val userId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    } ?: return@put call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

                    val body = call.receive<Map<String, String?>>()
                    val teamLeadId = body["teamLeadId"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    userService.updateTeamLead(userId, teamLeadId)
                        .onSuccess { call.respond(HttpStatusCode.OK, mapOf("message" to "Team lead updated")) }
                        .onFailure { error ->
                            call.respond(HttpStatusCode.BadRequest, mapOf("error" to (error.message ?: "Failed to update team lead")))
                        }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
                }
            }
        }
    }
}