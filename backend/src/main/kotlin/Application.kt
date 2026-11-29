package com.standuptrack.app

import com.standuptrack.app.activity.repository.ActivityRepository
import com.standuptrack.app.activity.repository.impl.ActivityRepositoryImpl
import com.standuptrack.app.activity.service.ActivityService
import com.standuptrack.app.analytics.service.AnalyticsService
import com.standuptrack.app.auth.service.AuthService
import com.standuptrack.app.config.DatabaseFactory
import com.standuptrack.app.notification.service.NotificationService
import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.organization.repository.impl.OrganizationRepositoryImpl
import com.standuptrack.app.plugins.*
import com.standuptrack.app.profile.service.ProfileService
import com.standuptrack.app.report.repository.DailyReportRepository
import com.standuptrack.app.report.repository.impl.DailyReportRepositoryImpl
import com.standuptrack.app.report.repository.ReportCommentRepository
import com.standuptrack.app.report.repository.impl.ReportCommentRepositoryImpl
import com.standuptrack.app.report.service.DailyReportService
import com.standuptrack.app.user.repository.UserRepository
import com.standuptrack.app.user.repository.impl.UserRepositoryImpl
import com.standuptrack.app.user.service.UserService
import com.standuptrack.app.support.service.SupportService
import com.example.ap.EmailService
import com.standuptrack.app.plugins.configureSerialization
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    configureCors()
    configureDatabase()
    configureSerialization()
    configureSecurity()
    configureMonitoring()

    val userRepository: UserRepository = UserRepositoryImpl()
    val organizationRepository: OrganizationRepository = OrganizationRepositoryImpl()
    val reportRepository: DailyReportRepository = DailyReportRepositoryImpl()
    val commentRepository: ReportCommentRepository = ReportCommentRepositoryImpl()
    val activityRepository: ActivityRepository = ActivityRepositoryImpl()

    val authService = AuthService(userRepository, organizationRepository)
    val activityService = ActivityService(activityRepository, userRepository)
    val userService = UserService(
        userRepository = userRepository,
        organizationRepository = organizationRepository,
        activityService = activityService,
        dailyReportRepository = reportRepository,
        activityRepository = activityRepository
    )
    val profileService = ProfileService(userRepository, organizationRepository)
    val reportService = DailyReportService(reportRepository, userRepository, activityService)
    val analyticsService = AnalyticsService(userRepository, reportRepository)
    val notificationService = NotificationService()  // ✅ Added
    val emailService = EmailService()
    val supportService = SupportService(userRepository, organizationRepository, emailService)

    environment.monitor.subscribe(ApplicationStopping) {
        println("Application is stopping - cleaning up resources...")

        try {
            authService.close()
            println("AuthService resources cleaned")
        } catch (e: Exception) {
            println("Error closing AuthService: ${e.message}")
        }

        try {
            emailService.close()
            println("EmailService resources cleaned")
        } catch (e: Exception) {
            println("Error closing EmailService: ${e.message}")
        }

        try {
            DatabaseFactory.close()
            println("Database connections closed")
        } catch (e: Exception) {
            println("Error closing database connections: ${e.message}")
        }

        println("All resources cleaned up")
    }

    configureRouting(
        authService = authService,
        userService = userService,
        profileService = profileService,
        reportService = reportService,
        commentRepository = commentRepository,
        activityService = activityService,
        analyticsService = analyticsService,
        notificationService = notificationService,
        supportService = supportService
    )
}