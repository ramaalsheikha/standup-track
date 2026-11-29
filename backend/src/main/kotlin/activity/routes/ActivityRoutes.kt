package com.standuptrack.app.activity.routes

import com.standuptrack.app.activity.service.ActivityService
import com.standuptrack.app.security.model.AuthUserPrincipal
import com.standuptrack.app.user.domain.Role
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Activity routes - should be called INSIDE authenticate { } block
 */
fun Route.activityRoutes(activityService: ActivityService) {

    route("/analytics") {
        /**
         * GET /api/analytics/recent-activity
         * Get recent activities for dashboard
         */
        get("/recent-activity") {
            //  FIXED: Changed from JWTPrincipal to AuthUserPrincipal
            val principal = call.principal<AuthUserPrincipal>()
                ?: return@get call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Unauthorized")
                )

            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 10
            val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

            activityService.getActivityFeed(
                organizationId = principal.organizationId,
                userRole = principal.role,
                limit = limit,
                offset = offset
            ).fold(
                onSuccess = { response ->
                    call.respond(HttpStatusCode.OK, response.activities)
                },
                onFailure = { error ->
                    when (error.message) {
                        "Only OWNER and TEAM_LEAD can view activity feed" ->
                            call.respond(
                                HttpStatusCode.Forbidden,
                                mapOf("error" to error.message)
                            )
                        else ->
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to (error.message ?: "Unknown error"))
                            )
                    }
                }
            )
        }

        /**
         * GET /api/analytics/activity-feed
         * Get full activity feed with pagination
         */
        get("/activity-feed") {
            // ✅ FIXED: Changed from JWTPrincipal to AuthUserPrincipal
            val principal = call.principal<AuthUserPrincipal>()
                ?: return@get call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Unauthorized")
                )

            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
            val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

            activityService.getActivityFeed(
                organizationId = principal.organizationId,
                userRole = principal.role,
                limit = limit,
                offset = offset
            ).fold(
                onSuccess = { response ->
                    call.respond(HttpStatusCode.OK, response)
                },
                onFailure = { error ->
                    when (error.message) {
                        "Only OWNER and TEAM_LEAD can view activity feed" ->
                            call.respond(
                                HttpStatusCode.Forbidden,
                                mapOf("error" to error.message)
                            )
                        else ->
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to (error.message ?: "Unknown error"))
                            )
                    }
                }
            )
        }

        /**
         * GET /api/analytics/my-activity
         * Get user's own activities
         */
        get("/my-activity") {
            // ✅ FIXED: Changed from JWTPrincipal to AuthUserPrincipal
            val principal = call.principal<AuthUserPrincipal>()
                ?: return@get call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Unauthorized")
                )

            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
            val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

            val activities = activityService.getUserActivities(
                userId = principal.userId,
                limit = limit,
                offset = offset
            )

            call.respond(HttpStatusCode.OK, activities)
        }
    }
}