package com.standuptrack.app.report.service

import com.standuptrack.app.activity.domain.ActivityType
import com.standuptrack.app.activity.service.ActivityService
import com.standuptrack.app.report.domain.DailyReport
import com.standuptrack.app.report.dto.*
import com.standuptrack.app.report.repository.DailyReportRepository
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import java.time.LocalDate
import java.util.UUID

class DailyReportService(
    private val reportRepository: DailyReportRepository,
    private val userRepository: UserRepository,
    private val activityService: ActivityService
) {

    fun createReport(
        userId: UUID,
        organizationId: UUID,
        request: CreateReportRequest
    ): Result<ReportResponse> {
        return try {
            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))

            if (user.organizationId != organizationId) {
                return Result.failure(Exception("User does not belong to this organization"))
            }

            val existingReport = reportRepository.findByUserAndDate(userId, request.reportDate)
            if (existingReport != null) {
                return Result.failure(Exception("Report already exists for this date"))
            }

            if (request.productiveHours < 0 || request.productiveHours > 24) {
                return Result.failure(Exception("Productive hours must be between 0 and 24"))
            }

            val report = reportRepository.create(
                userId = userId,
                organizationId = organizationId,
                reportDate = request.reportDate,
                whatDidIDo = request.whatDidIDo.trim(),
                whatWillIDo = request.whatWillIDo.trim(),
                blockers = request.blockers?.trim(),
                productiveHours = request.productiveHours,
                scheduleType = request.scheduleType,
                workLocation = request.workLocation,
                attendedStandup = request.attendedStandup,
                missedReason = request.missedReason?.trim(),
                isAbsent = request.isAbsent,
                isPrivate = request.isPrivate,
                absentReason = request.absentReason?.trim()
            )

            // Log activity
            activityService.logActivity(
                organizationId = organizationId,
                userId = userId,
                activityType = ActivityType.REPORT_SUBMITTED,
                description = "${user.name} submitted daily report",
                metadata = mapOf(
                    "reportId" to report.id.toString(),
                    "reportDate" to report.reportDate.toString(),
                    "productiveHours" to report.productiveHours.toString()
                )
            )

            Result.success(report.toResponse(user.name, user.email, user.role))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getReport(
        reportId: UUID,
        userId: UUID,
        organizationId: UUID,
        userRole: Role
    ): Result<ReportResponse> {
        return try {
            val report = reportRepository.findById(reportId)
                ?: return Result.failure(Exception("Report not found"))

            if (!canAccessReport(report, userId, organizationId, userRole)) {
                return Result.failure(Exception("Access denied"))
            }

            val user = userRepository.findById(report.userId)
                ?: return Result.failure(Exception("User not found"))

            Result.success(report.toResponse(user.name, user.email, user.role))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserReports(
        userId: UUID,
        limit: Int? = 50,
        offset: Int? = 0
    ): List<ReportResponse> {
        val reports = reportRepository.findByUser(userId, limit, offset)
        val user = userRepository.findById(userId) ?: return emptyList()

        return reports.map { it.toResponse(user.name, user.email, user.role) }
    }

    fun getOrganizationReports(
        organizationId: UUID,
        userRole: Role,
        limit: Int? = 50,
        offset: Int? = 0
    ): Result<List<ReportResponse>> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view organization reports"))
            }

            val reports = reportRepository.findByOrganization(organizationId, limit, offset)
            val userMap = reports.map { it.userId }.distinct().associateWith { userId ->
                userRepository.findById(userId)
            }

            val responses = reports.mapNotNull { report ->
                userMap[report.userId]?.let { user ->
                    report.toResponse(user.name, user.email, user.role)
                }
            }

            Result.success(responses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTodayReports(organizationId: UUID, userRole: Role): Result<List<ReportResponse>> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view today's reports"))
            }

            val reports = reportRepository.findTodayReports(organizationId)
            val userMap = reports.map { it.userId }.distinct().associateWith { userId ->
                userRepository.findById(userId)
            }

            val responses = reports.mapNotNull { report ->
                userMap[report.userId]?.let { user ->
                    report.toResponse(user.name, user.email, user.role)
                }
            }

            Result.success(responses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun updateReport(
        reportId: UUID,
        userId: UUID,
        organizationId: UUID,
        userRole: Role,
        request: UpdateReportRequest
    ): Result<ReportResponse> {
        return try {
            val report = reportRepository.findById(reportId)
                ?: return Result.failure(Exception("Report not found"))

            if (report.organizationId != organizationId) {
                return Result.failure(Exception("Access denied"))
            }

            val canUpdate = when (userRole) {
                Role.OWNER -> true
                Role.TEAM_LEAD -> {
                    // TEAM_LEAD can update own reports or reports of their team members
                    report.userId == userId || run {
                        val reportOwner = userRepository.findById(report.userId)
                        reportOwner?.teamLeadId == userId
                    }
                }
                else -> report.userId == userId  // TEAM_MEMBER can only update own
            }
            if (!canUpdate) {
                return Result.failure(Exception("Access denied: you can only update your own or your team members' reports"))
            }

            request.productiveHours?.let { hours ->
                if (hours < 0 || hours > 24) {
                    return Result.failure(Exception("Productive hours must be between 0 and 24"))
                }
            }

            val updated = reportRepository.update(
                reportId = reportId,
                whatDidIDo = request.whatDidIDo?.trim(),
                whatWillIDo = request.whatWillIDo?.trim(),
                blockers = request.blockers?.trim(),
                productiveHours = request.productiveHours,
                scheduleType = request.scheduleType,
                workLocation = request.workLocation,
                attendedStandup = request.attendedStandup,
                missedReason = request.missedReason?.trim(),
                isAbsent = request.isAbsent,
                isPrivate = request.isPrivate,
                absentReason = request.absentReason?.trim()
            )

            if (!updated) {
                return Result.failure(Exception("Failed to update report"))
            }

            // Log activity
            val user = userRepository.findById(report.userId)
            user?.let {
                activityService.logActivity(
                    organizationId = organizationId,
                    userId = report.userId,
                    activityType = ActivityType.REPORT_UPDATED,
                    description = "${it.name} updated their daily report",
                    metadata = mapOf(
                        "reportId" to reportId.toString(),
                        "reportDate" to report.reportDate.toString()
                    )
                )
            }

            getReport(reportId, userId, organizationId, userRole)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteReport(
        reportId: UUID,
        userId: UUID,
        organizationId: UUID,
        userRole: Role
    ): Result<String> {
        return try {
            val report = reportRepository.findById(reportId)
                ?: return Result.failure(Exception("Report not found"))

            if (report.organizationId != organizationId) {
                return Result.failure(Exception("Access denied"))
            }

            val canDelete = when (userRole) {
                Role.OWNER -> true
                Role.TEAM_LEAD -> {
                    // TEAM_LEAD can delete own reports or reports of their team members
                    report.userId == userId || run {
                        val reportOwner = userRepository.findById(report.userId)
                        reportOwner?.teamLeadId == userId
                    }
                }
                else -> report.userId == userId  // TEAM_MEMBER can only delete own
            }
            if (!canDelete) {
                return Result.failure(Exception("Access denied: you can only delete your own or your team members' reports"))
            }

            val deleted = reportRepository.delete(reportId)
            if (!deleted) {
                return Result.failure(Exception("Failed to delete report"))
            }

            Result.success("Report deleted successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getReportSummary(organizationId: UUID, userRole: Role): Result<ReportSummary> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view summary"))
            }

            val totalReports = reportRepository.countByOrganization(organizationId)
            val todayReports = reportRepository.findTodayReports(organizationId).size
            val avgHours = reportRepository.getOrganizationAverageProductiveHours(organizationId)

            val totalUsers = userRepository.findByOrganization(organizationId).size
            val completionRate = if (totalUsers > 0) {
                (todayReports.toDouble() / totalUsers.toDouble()) * 100
            } else {
                0.0
            }

            Result.success(
                ReportSummary(
                    totalReports = totalReports.toInt(),
                    completionRate = completionRate,
                    avgProductiveHours = avgHours,
                    reportsToday = todayReports
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserReportStats(
        userId: UUID,
        organizationId: UUID,
        requestingUserRole: Role
    ): Result<UserReportStats> {
        return try {
            if (requestingUserRole != Role.OWNER && requestingUserRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view user stats"))
            }

            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))

            if (user.organizationId != organizationId) {
                return Result.failure(Exception("Access denied"))
            }

            val reports = reportRepository.findByUser(userId)
            val avgHours = reportRepository.getAverageProductiveHours(userId)

            val thirtyDaysAgo = LocalDate.now().minusDays(30)
            val reportsInLast30Days = reportRepository.countByUserAndDateRange(
                userId, thirtyDaysAgo, LocalDate.now()
            )
            val completionRate = (reportsInLast30Days.toDouble() / 30.0) * 100

            val lastReport = reports.maxByOrNull { it.reportDate }

            Result.success(
                UserReportStats(
                    userId = userId,
                    userName = user.name,
                    totalReports = reports.size,
                    avgProductiveHours = avgHours,
                    completionRate = completionRate,
                    lastReportDate = lastReport?.reportDate
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Returns reports visible to the calling user based on their role,
     * excluding the caller's own report (served separately by /reports/my-reports):
     *   OWNER       → all org reports
     *   TEAM_LEAD   → team members' + owner reports
     *   TEAM_MEMBER → teammates' (same teamLeadId) + team lead's + owner reports
     *
     * Used by the /reports/my-team endpoint (all roles).
     */
    fun getMyTeamReports(
        userId: UUID,
        organizationId: UUID,
        userRole: Role
    ): Result<List<ReportResponse>> {
        return try {
            val allOrgReports = reportRepository.findByOrganization(organizationId)
            val allOrgUsers   = userRepository.findByOrganization(organizationId)
            val ownerIds      = allOrgUsers.filter { it.role == Role.OWNER }.map { it.id }.toSet()

            val visibleReports = when (userRole) {
                Role.OWNER -> allOrgReports

                Role.TEAM_LEAD -> {
                    val teamMemberIds = userRepository.findByTeamLead(userId).map { it.id }.toSet()
                    allOrgReports.filter { r ->
                        r.userId != userId && (
                            r.userId in teamMemberIds ||   // team members managed by this lead
                            r.userId in ownerIds           // owner broadcasts
                        )
                    }
                }

                else -> {
                    // TEAM_MEMBER
                    val currentUser = userRepository.findById(userId)
                    val teamLeadId  = currentUser?.teamLeadId
                        ?: currentUser?.createdBy?.let { cbId ->
                            val creator = userRepository.findById(cbId)
                            if (creator?.role == Role.TEAM_LEAD) cbId else null
                        }
                    val siblingIds  = if (teamLeadId != null)
                        userRepository.findByTeamLead(teamLeadId).map { it.id }.toSet()
                    else emptySet()

                    allOrgReports.filter { r ->
                        r.userId != userId && (
                            r.userId in siblingIds ||      // teammates
                            r.userId == teamLeadId ||      // their team lead
                            r.userId in ownerIds            // owner broadcasts
                        )
                    }
                }
            }

            val userMap = visibleReports.map { it.userId }.distinct()
                .associateWith { id -> userRepository.findById(id) }

            val responses = visibleReports
                .sortedByDescending { it.reportDate }
                .mapNotNull { report ->
                    userMap[report.userId]?.let { user ->
                        report.toResponse(user.name, user.email, user.role)
                    }
                }

            Result.success(responses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mirrors the visibility policy of [getMyTeamReports] so that the detail
     * endpoint (/reports/{id}) never 404s on a report the list endpoint
     * already shows the user.
     */
    private fun canAccessReport(
        report: DailyReport,
        userId: UUID,
        organizationId: UUID,
        userRole: Role
    ): Boolean {
        if (report.organizationId != organizationId) {
            return false
        }

        if (userRole == Role.OWNER || report.userId == userId) {
            return true
        }

        val allOrgUsers = userRepository.findByOrganization(organizationId)
        val ownerIds     = allOrgUsers.filter { it.role == Role.OWNER }.map { it.id }.toSet()

        if (report.userId in ownerIds) {
            return true // owner broadcasts are visible to everyone
        }

        return when (userRole) {
            Role.TEAM_LEAD -> {
                val teamMemberIds = userRepository.findByTeamLead(userId).map { it.id }.toSet()
                report.userId in teamMemberIds
            }

            else -> {
                // TEAM_MEMBER / TRAINEE
                val currentUser = userRepository.findById(userId)
                val teamLeadId  = currentUser?.teamLeadId
                    ?: currentUser?.createdBy?.let { cbId ->
                        val creator = userRepository.findById(cbId)
                        if (creator?.role == Role.TEAM_LEAD) cbId else null
                    }
                val siblingIds  = if (teamLeadId != null)
                    userRepository.findByTeamLead(teamLeadId).map { it.id }.toSet()
                else emptySet()

                report.userId in siblingIds || report.userId == teamLeadId
            }
        }
    }

    /**
     * ✅ UPDATED: Extension function now includes userRole parameter
     */
    private fun DailyReport.toResponse(userName: String, userEmail: String, userRole: Role) = ReportResponse(
        id = id,
        userId = userId,
        userName = userName,
        userEmail = userEmail,
        userRole = userRole,
        organizationId = organizationId,
        reportDate = reportDate,
        whatDidIDo = whatDidIDo,
        whatWillIDo = whatWillIDo,
        blockers = blockers,
        productiveHours = productiveHours,
        scheduleType = scheduleType,
        workLocation = workLocation,
        attendedStandup = attendedStandup,
        missedReason = missedReason,
        isAbsent = isAbsent,
        isPrivate = isPrivate,
        absentReason = absentReason,
        submittedAt = submittedAt,
        updatedAt = updatedAt
    )
}