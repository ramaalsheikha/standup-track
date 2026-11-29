package com.standuptrack.app.analytics.service

import com.standuptrack.app.analytics.dto.*
import com.standuptrack.app.report.repository.DailyReportRepository
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import java.time.LocalDate
import java.util.UUID

class AnalyticsService(
    private val userRepository: UserRepository,
    private val reportRepository: DailyReportRepository
) {

    /**
     * Get dashboard overview statistics
     */
    fun getDashboardOverview(organizationId: UUID, userRole: Role): Result<DashboardOverview> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view dashboard"))
            }

            val allUsers = userRepository.findByOrganization(organizationId)
            val weekAgo = LocalDate.now().minusWeeks(1)
            val monthAgo = LocalDate.now().minusMonths(1)

            // Total users by role (exclude owner)
            val totalUsers = allUsers.size - 1
            val teamLeads = allUsers.count { it.role == Role.TEAM_LEAD }
            val trainees = allUsers.count { it.role == Role.TEAM_MEMBER }

            // Users added this week/month
            val usersAddedThisWeek = allUsers.count {
                it.joinedAt.toLocalDate().isAfter(weekAgo)
            }
            val teamLeadsAddedThisMonth = allUsers.count {
                it.role == Role.TEAM_LEAD && it.joinedAt.toLocalDate().isAfter(monthAgo)
            }
            val traineesAddedThisWeek = allUsers.count {
                it.role == Role.TEAM_MEMBER && it.joinedAt.toLocalDate().isAfter(weekAgo)
            }

            // Reports today
            val todayReports = reportRepository.findTodayReports(organizationId)
            val reportsToday = todayReports.size

            // Completion rate
            val completionRate = if (totalUsers > 0) {
                (reportsToday.toDouble() / totalUsers.toDouble()) * 100
            } else 0.0

            Result.success(
                DashboardOverview(
                    totalUsers = totalUsers,
                    usersAddedThisWeek = usersAddedThisWeek,
                    teamLeads = teamLeads,
                    teamLeadsAddedThisMonth = teamLeadsAddedThisMonth,
                    trainees = trainees,
                    traineesAddedThisWeek = traineesAddedThisWeek,
                    reportsToday = reportsToday,
                    reportCompletionRate = completionRate
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * ✅ ENHANCED: Get organization insights with benchmarks
     */
    fun getOrganizationInsights(organizationId: UUID, userRole: Role): Result<OrganizationInsights> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view insights"))
            }

            val allUsers = userRepository.findByOrganization(organizationId)
            val totalUsers = allUsers.size - 1  // Exclude owner
            val last30Days = LocalDate.now().minusDays(30)
            val last60Days = LocalDate.now().minusDays(60)

            // ✅ ENHANCED: Average Daily Reports with Benchmark
            val reportsLast30Days = reportRepository.findByDateRange(
                organizationId, last30Days, LocalDate.now()
            )
            val avgDailyReports = reportsLast30Days.size.toDouble() / 30.0
            val expectedDailyReports = totalUsers  // Target: 1 report per user per day
            val reportComplianceRate = if (expectedDailyReports > 0) {
                (avgDailyReports / expectedDailyReports.toDouble()) * 100
            } else 0.0

            // ✅ ENHANCED: Team Growth with Status
            val usersLast30Days = allUsers.count {
                it.joinedAt.toLocalDate().isAfter(last30Days)
            }
            val usersPrevious30Days = allUsers.count {
                it.joinedAt.toLocalDate().isAfter(last60Days) &&
                        it.joinedAt.toLocalDate().isBefore(last30Days)
            }
            val teamGrowthPercentage = if (usersPrevious30Days > 0) {
                ((usersLast30Days - usersPrevious30Days).toDouble() / usersPrevious30Days.toDouble()) * 100
            } else if (usersLast30Days > 0) {
                100.0
            } else 0.0

            val teamGrowthStatus = when {
                teamGrowthPercentage > 5 -> "Growing"
                teamGrowthPercentage < -5 -> "Declining"
                else -> "Stable"
            }

            // ✅ ENHANCED: Active Streaks with Engagement Rate
            val activeStreaks = calculateActiveStreaks(organizationId, allUsers)
            val engagementRate = if (totalUsers > 0) {
                (activeStreaks.toDouble() / totalUsers.toDouble()) * 100
            } else 0.0

            Result.success(
                OrganizationInsights(
                    avgDailyReports = avgDailyReports,
                    expectedDailyReports = expectedDailyReports,
                    reportComplianceRate = reportComplianceRate,
                    teamGrowthPercentage = teamGrowthPercentage,
                    teamGrowthStatus = teamGrowthStatus,
                    activeStreaks = activeStreaks,
                    totalUsers = totalUsers,
                    engagementRate = engagementRate
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get team performance metrics
     */
    fun getTeamPerformance(organizationId: UUID, userRole: Role): Result<TeamPerformance> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view team performance"))
            }

            val allUsers = userRepository.findByOrganization(organizationId)
            val last30Days = LocalDate.now().minusDays(30)

            // Report submission rate (last 30 days)
            val reportsLast30Days = reportRepository.findByDateRange(
                organizationId, last30Days, LocalDate.now()
            )
            val expectedReports = allUsers.size * 30
            val reportSubmissionRate = if (expectedReports > 0) {
                (reportsLast30Days.size.toDouble() / expectedReports.toDouble()) * 100
            } else 0.0

            // Active team leads (submitted report this week)
            val weekAgo = LocalDate.now().minusWeeks(1)
            val reportsThisWeek = reportRepository.findByDateRange(
                organizationId, weekAgo, LocalDate.now()
            )
            val teamLeads = allUsers.filter { it.role == Role.TEAM_LEAD }
            val activeTeamLeadIds = reportsThisWeek
                .filter { report ->
                    teamLeads.any { it.id == report.userId }
                }
                .map { it.userId }
                .distinct()

            val activeTeamLeadsCount = activeTeamLeadIds.size
            val activeTeamLeadsPercentage = if (teamLeads.isNotEmpty()) {
                (activeTeamLeadsCount.toDouble() / teamLeads.size.toDouble()) * 100
            } else 0.0

            // Trainee engagement (team members reporting this week)
            val trainees = allUsers.filter { it.role == Role.TEAM_MEMBER }
            val activeTraineeIds = reportsThisWeek
                .filter { report ->
                    trainees.any { it.id == report.userId }
                }
                .map { it.userId }
                .distinct()

            val traineeEngagement = if (trainees.isNotEmpty()) {
                (activeTraineeIds.size.toDouble() / trainees.size.toDouble()) * 100
            } else 0.0

            Result.success(
                TeamPerformance(
                    reportSubmissionRate = reportSubmissionRate,
                    activeTeamLeads = activeTeamLeadsCount,
                    activeTeamLeadsPercentage = activeTeamLeadsPercentage,
                    traineeEngagement = traineeEngagement
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get detailed user performance for all users
     */
    fun getAllUsersPerformance(
        organizationId: UUID,
        userRole: Role
    ): Result<List<UserPerformanceDetail>> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view user performance"))
            }

            val allUsers = userRepository.findByOrganization(organizationId)
            val weekAgo = LocalDate.now().minusWeeks(1)
            val monthAgo = LocalDate.now().minusMonths(1)
            val thirtyDaysAgo = LocalDate.now().minusDays(30)

            val performances = allUsers.map { user ->
                val allReports = reportRepository.findByUser(user.id)
                val reportsThisWeek = reportRepository.findByDateRange(
                    organizationId, weekAgo, LocalDate.now()
                ).count { it.userId == user.id }

                val reportsThisMonth = reportRepository.findByDateRange(
                    organizationId, monthAgo, LocalDate.now()
                ).count { it.userId == user.id }

                val avgProductiveHours = reportRepository.getAverageProductiveHours(user.id)

                val reportsLast30Days = reportRepository.countByUserAndDateRange(
                    user.id, thirtyDaysAgo, LocalDate.now()
                )
                val completionRate = (reportsLast30Days.toDouble() / 30.0) * 100

                val lastReport = allReports.maxByOrNull { it.reportDate }
                val currentStreak = calculateUserStreak(user.id, organizationId)

                UserPerformanceDetail(
                    userId = user.id,
                    userName = user.name,
                    userEmail = user.email,
                    role = user.role.name,
                    totalReports = allReports.size,
                    reportsThisWeek = reportsThisWeek,
                    reportsThisMonth = reportsThisMonth,
                    avgProductiveHours = avgProductiveHours,
                    completionRate = completionRate,
                    lastReportDate = lastReport?.reportDate,
                    currentStreak = currentStreak
                )
            }

            Result.success(performances.sortedByDescending { it.completionRate })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get report trends over time
     */
    fun getReportTrends(
        organizationId: UUID,
        userRole: Role,
        days: Int = 30
    ): Result<List<ReportTrendData>> {
        return try {
            if (userRole != Role.OWNER && userRole != Role.TEAM_LEAD) {
                return Result.failure(Exception("Only OWNER and TEAM_LEAD can view trends"))
            }

            val startDate = LocalDate.now().minusDays(days.toLong())
            val reports = reportRepository.findByDateRange(organizationId, startDate, LocalDate.now())

            val trendData = reports.groupBy { it.reportDate }
                .map { (date, dayReports) ->
                    ReportTrendData(
                        date = date,
                        reportCount = dayReports.size,
                        avgProductiveHours = dayReports.map { it.productiveHours }.average()
                    )
                }
                .sortedBy { it.date }

            Result.success(trendData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Calculate active streaks (users with 7+ consecutive reports)
     */
    private fun calculateActiveStreaks(organizationId: UUID, users: List<com.standuptrack.app.user.domain.User>): Int {
        return users.count { user ->
            calculateUserStreak(user.id, organizationId) >= 7
        }
    }

    /**
     * Calculate streak for a specific user
     */
    private fun calculateUserStreak(userId: UUID, organizationId: UUID): Int {
        var streak = 0
        var currentDate = LocalDate.now()

        // Check up to 30 days back
        repeat(30) {
            val report = reportRepository.findByUserAndDate(userId, currentDate)
            if (report != null) {
                streak++
                currentDate = currentDate.minusDays(1)
            } else {
                return streak
            }
        }

        return streak
    }
}