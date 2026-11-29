package com.standuptrack.app.analytics.routes

import com.standuptrack.app.analytics.service.AnalyticsService
import com.standuptrack.app.security.model.AuthUserPrincipal
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.analyticsRoutes(analyticsService: AnalyticsService) {
    authenticate("auth-jwt") {
        route("/analytics") {

            /**
             * ✅ ENHANCED: Get complete dashboard with benchmarks
             * Combines overview + insights with meaningful metrics
             */
            get("/dashboard") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    // Get dashboard overview
                    val overviewResult = analyticsService.getDashboardOverview(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    )

                    if (overviewResult.isFailure) {
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (overviewResult.exceptionOrNull()?.message ?: "Access denied"))
                        )
                        return@get
                    }

                    val overview = overviewResult.getOrThrow()

                    // Get organization insights with benchmarks
                    val insightsResult = analyticsService.getOrganizationInsights(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    )

                    if (insightsResult.isFailure) {
                        // If insights fail, just return overview
                        call.respond(HttpStatusCode.OK, overview)
                        return@get
                    }

                    val insights = insightsResult.getOrThrow()

                    // ✅ Combine both with benchmarks
                    val completeDashboard = mapOf(
                        // Overview fields
                        "totalUsers" to overview.totalUsers,
                        "usersAddedThisWeek" to overview.usersAddedThisWeek,
                        "teamLeads" to overview.teamLeads,
                        "teamLeadsAddedThisMonth" to overview.teamLeadsAddedThisMonth,
                        "trainees" to overview.trainees,
                        "traineesAddedThisWeek" to overview.traineesAddedThisWeek,
                        "reportsToday" to overview.reportsToday,
                        "reportCompletionRate" to overview.reportCompletionRate,

                        //  Insights with Benchmarks
                        // Average Daily Reports
                        "avgDailyReports" to insights.avgDailyReports,
                        "expectedDailyReports" to insights.expectedDailyReports,
                        "reportComplianceRate" to insights.reportComplianceRate,

                        // Team Growth
                        "teamGrowthPercentage" to insights.teamGrowthPercentage,
                        "teamGrowthStatus" to insights.teamGrowthStatus,

                        // Active Streaks
                        "activeStreaks" to insights.activeStreaks,
                        "totalUsers" to insights.totalUsers,
                        "engagementRate" to insights.engagementRate
                    )

                    call.respond(HttpStatusCode.OK, completeDashboard)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch dashboard overview")
                    )
                }
            }

            // Get team performance metrics
            get("/team-performance") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    analyticsService.getTeamPerformance(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { performance ->
                        call.respond(HttpStatusCode.OK, performance)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch team performance")
                    )
                }
            }

            // Get organization insights (separate endpoint for backward compatibility)
            get("/insights") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    analyticsService.getOrganizationInsights(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { insights ->
                        call.respond(HttpStatusCode.OK, insights)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch insights")
                    )
                }
            }

            // Get all users performance
            get("/users-performance") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!

                    analyticsService.getAllUsersPerformance(
                        organizationId = principal.organizationId,
                        userRole = principal.role
                    ).onSuccess { performances ->
                        call.respond(HttpStatusCode.OK, performances)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch user performance")
                    )
                }
            }

            // Get report trends
            get("/trends") {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val days = call.request.queryParameters["days"]?.toIntOrNull() ?: 30

                    analyticsService.getReportTrends(
                        organizationId = principal.organizationId,
                        userRole = principal.role,
                        days = days
                    ).onSuccess { trends ->
                        call.respond(HttpStatusCode.OK, trends)
                    }.onFailure { error ->
                        call.respond(
                            HttpStatusCode.Forbidden,
                            mapOf("error" to (error.message ?: "Access denied"))
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Failed to fetch trends")
                    )
                }
            }
        }
    }
}