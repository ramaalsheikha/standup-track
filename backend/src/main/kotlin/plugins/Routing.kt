package com.standuptrack.app.plugins

import com.standuptrack.app.activity.routes.activityRoutes
import com.standuptrack.app.activity.service.ActivityService
import com.standuptrack.app.analytics.routes.analyticsRoutes
import com.standuptrack.app.analytics.service.AnalyticsService
import com.standuptrack.app.auth.route.authRoutes
import com.standuptrack.app.auth.service.AuthService
import com.standuptrack.app.notification.routes.notificationRoutes
import com.standuptrack.app.notification.service.NotificationService
import com.standuptrack.app.profile.route.profileRoutes
import com.standuptrack.app.profile.service.ProfileService
import com.standuptrack.app.report.repository.ReportCommentRepository
import com.standuptrack.app.report.routes.reportRoutes
import com.standuptrack.app.report.service.DailyReportService
import com.standuptrack.app.support.routes.supportRoutes
import com.standuptrack.app.support.service.SupportService
import com.standuptrack.app.user.routes.userRoutes
import com.standuptrack.app.user.service.UserService
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(
    authService: AuthService,
    userService: UserService,
    profileService: ProfileService,
    reportService: DailyReportService,
    commentRepository: ReportCommentRepository,
    activityService: ActivityService,
    analyticsService: AnalyticsService,
    notificationService: NotificationService,
    supportService: SupportService
) {
    routing {
        // Public routes
        get("/") {
            call.respondText("StandUp Track API v1.0 - Server is running!")
        }

        get("/health") {
            call.respond(
                mapOf(
                    "status" to "healthy",
                    "timestamp" to System.currentTimeMillis()
                )
            )
        }

        // API routes
        route("/api") {
            // Public authentication routes (login, register, etc)
            authRoutes(authService)

            // Protected routes - require JWT authentication
            authenticate("auth-jwt") {  // ✅ Added configuration name
                // User management routes
                userRoutes(userService)

                // Profile routes
                profileRoutes(profileService)

                // Daily report routes (includes comment sub-routes)
                reportRoutes(reportService, commentRepository)

                // Activity feed routes
                activityRoutes(activityService)

                // Analytics & dashboard routes
                analyticsRoutes(analyticsService)

                // Notification routes
                notificationRoutes(notificationService)

                // Help & support routes
                supportRoutes(supportService)
            }
        }
    }
}