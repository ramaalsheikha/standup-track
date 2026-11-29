package com.standuptrack.app.report.routes

import com.standuptrack.app.report.dto.CreateReportRequest
import com.standuptrack.app.report.dto.ReportCommentRequest
import com.standuptrack.app.report.dto.UpdateReportRequest
import com.standuptrack.app.report.repository.ReportCommentRepository
import com.standuptrack.app.report.service.DailyReportService
import com.standuptrack.app.security.model.AuthUserPrincipal
import com.standuptrack.app.user.domain.Role
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.reportRoutes(
    reportService: DailyReportService,
    commentRepository: ReportCommentRepository
) {
    authenticate("auth-jwt") {
        route("/reports") {

            // Create a new report
            post {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val request = call.receive<CreateReportRequest>()

                    reportService.createReport(
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        request = request
                    ).onSuccess { report ->
                        call.respond(HttpStatusCode.Created, report)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Failed to create report"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid request body")
                    )
                }
            }

            // Get user's own reports
            get("/my-reports") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val limit = call.request.queryParameters["limit"]?.toIntOrNull()
                    val offset = call.request.queryParameters["offset"]?.toIntOrNull()

                    val reports = reportService.getUserReports(principal.userId, limit, offset)
                    call.respond(HttpStatusCode.OK, reports)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch reports")
                    )
                }
            }

            // Get all reports for organization (OWNER/TEAM_LEAD only)
            get {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val limit = call.request.queryParameters["limit"]?.toIntOrNull()
                    val offset = call.request.queryParameters["offset"]?.toIntOrNull()

                    reportService.getOrganizationReports(
                        organizationId = principal.organizationId,
                        userRole = principal.role,
                        limit = limit,
                        offset = offset
                    ).onSuccess { reports ->
                        call.respond(HttpStatusCode.OK, reports)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch reports")
                    )
                }
            }

            // Get today's reports
            get("/today") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    reportService.getTodayReports(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { reports ->
                        call.respond(HttpStatusCode.OK, reports)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch today's reports")
                    )
                }
            }

            // Get report summary
            get("/summary") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    reportService.getReportSummary(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { summary ->
                        call.respond(HttpStatusCode.OK, summary)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch summary")
                    )
                }
            }

            // Get team-filtered reports (available to all roles)
            // OWNER → all org reports
            // TEAM_LEAD → own + team members' + owner reports
            // TEAM_MEMBER → own + teammates' + team lead's + owner reports
            get("/my-team") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    reportService.getMyTeamReports(
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { reports ->
                        call.respond(HttpStatusCode.OK, reports)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.InternalServerError,
                            mapOf("error" to (error.message ?: "Failed to fetch reports"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch reports")
                    )
                }
            }

            // Get specific report by ID
            get("/{id}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    if (reportId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid report ID")
                        )
                        return@get
                    }

                    reportService.getReport(
                        reportId = reportId,
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { report ->
                        call.respond(HttpStatusCode.OK, report)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to (error.message ?: "Report not found"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch report")
                    )
                }
            }

            // Update a report
            put("/{id}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    if (reportId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid report ID")
                        )
                        return@put
                    }

                    val request = call.receive<UpdateReportRequest>()

                    reportService.updateReport(
                        reportId = reportId,
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        userRole = principal.role,
                        request = request
                    ).onSuccess { report ->
                        call.respond(HttpStatusCode.OK, report)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Failed to update report"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid request body")
                    )
                }
            }

            // ✅ FIXED: Update productive hours only
            put("/{id}/hours") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    if (reportId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid report ID")
                        )
                        return@put
                    }

                    // Expect body: {"productiveHours": 9.0}
                    val body = call.receive<Map<String, Any>>()
                    val productiveHours = (body["productiveHours"] as? Number)?.toDouble()
                        ?: return@put call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "productiveHours is required")
                        )

                    // Validate hours
                    if (productiveHours < 0 || productiveHours > 24) {
                        return@put call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Productive hours must be between 0 and 24")
                        )
                    }

                    // ✅ FIXED: Include missedReason parameter (set to null)
                    val request = UpdateReportRequest(
                        whatDidIDo = null,
                        whatWillIDo = null,
                        blockers = null,
                        productiveHours = productiveHours,
                        scheduleType = null,
                        workLocation = null,
                        attendedStandup = null,
                        missedReason = null  // ✅ Added this parameter
                    )

                    reportService.updateReport(
                        reportId = reportId,
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        userRole = principal.role,
                        request = request
                    ).onSuccess { report ->
                        call.respond(HttpStatusCode.OK, report)
                    }.onFailure { error ->
                        when (error.message) {
                            "Report not found" ->
                                call.respond(HttpStatusCode.NotFound, mapOf("error" to error.message))
                            "Only report owner or OWNER can update reports" ->
                                call.respond(HttpStatusCode.Forbidden, mapOf("error" to error.message))
                            "Access denied" ->
                                call.respond(HttpStatusCode.Forbidden, mapOf("error" to error.message))
                            else ->
                                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (error.message ?: "Failed to update hours")))
                        }
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid request body")
                    )
                }
            }

            // Delete a report
            delete("/{id}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    if (reportId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid report ID")
                        )
                        return@delete
                    }

                    reportService.deleteReport(
                        reportId = reportId,
                        userId = principal.userId,
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { message ->
                        call.respond(HttpStatusCode.OK, mapOf("message" to message))
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Failed to delete report"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to delete report")
                    )
                }
            }

            // ── Comments / Feedback ────────────────────────────────────────────

            // GET /reports/{id}/comments — fetch all comments for a report (all roles)
            get("/{id}/comments") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }
                    if (reportId == null) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid report ID"))
                        return@get
                    }
                    val comments = commentRepository.getComments(reportId)
                    call.respond(HttpStatusCode.OK, comments)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to fetch comments"))
                }
            }

            // POST /reports/{id}/comments — add feedback (OWNER and TEAM_LEAD only)
            post("/{id}/comments") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    if (principal.role != Role.OWNER && principal.role != Role.TEAM_LEAD) {
                        call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only OWNER and TEAM_LEAD can add feedback"))
                        return@post
                    }
                    val reportId = call.parameters["id"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }
                    if (reportId == null) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid report ID"))
                        return@post
                    }
                    val body = call.receive<ReportCommentRequest>()
                    if (body.content.isBlank()) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Content cannot be empty"))
                        return@post
                    }
                    val comment = commentRepository.addComment(
                        reportId = reportId,
                        userId = principal.userId,
                        orgId = principal.organizationId,
                        content = body.content.trim()
                    )
                    call.respond(HttpStatusCode.Created, comment)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to add comment"))
                }
            }

            // DELETE /reports/{reportId}/comments/{commentId}
            delete("/{reportId}/comments/{commentId}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val commentId = call.parameters["commentId"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }
                    if (commentId == null) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid comment ID"))
                        return@delete
                    }
                    val deleted = commentRepository.deleteComment(commentId, principal.userId, principal.role)
                    if (deleted) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Comment deleted"))
                    } else {
                        call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Access denied or comment not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to delete comment"))
                }
            }

            // Get user stats
            get("/stats/{userId}") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val userId = call.parameters["userId"]?.let {
                        try { UUID.fromString(it) } catch (e: Exception) { null }
                    }

                    if (userId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid user ID")
                        )
                        return@get
                    }

                    reportService.getUserReportStats(
                        userId = userId,
                        organizationId = principal.organizationId,
                        requestingUserRole = principal.role
                    ).onSuccess { stats ->
                        call.respond(HttpStatusCode.OK, stats)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch stats")
                    )
                }
            }
        }
    }
}