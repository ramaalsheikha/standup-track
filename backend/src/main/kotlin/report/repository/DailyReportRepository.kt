package com.standuptrack.app.report.repository

import com.standuptrack.app.report.domain.DailyReport
import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation
import java.time.LocalDate
import java.util.UUID

interface DailyReportRepository {

    // Create a new daily report

    fun create(
        userId: UUID,
        organizationId: UUID,
        reportDate: LocalDate,
        whatDidIDo: String,
        whatWillIDo: String,
        blockers: String?,
        productiveHours: Double,
        scheduleType: ScheduleType,
        workLocation: WorkLocation,
        attendedStandup: String,  // ✅ Changed from Boolean to String
        missedReason: String?,  // ✅ Added new parameter
        isAbsent: Boolean = false,
        isPrivate: Boolean = false,
        absentReason: String? = null
    ): DailyReport


    // Find report by ID
    fun findById(reportId: UUID): DailyReport?


    // Find report by user and date
    fun findByUserAndDate(userId: UUID, reportDate: LocalDate): DailyReport?


    // Get all reports for a user
    fun findByUser(userId: UUID, limit: Int? = null, offset: Int? = null): List<DailyReport>


    // Get all reports for an organization
    fun findByOrganization(organizationId: UUID, limit: Int? = null, offset: Int? = null): List<DailyReport>


    // Get reports for a specific date range
    fun findByDateRange(
        organizationId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DailyReport>


    // Get reports for today in an organization
    fun findTodayReports(organizationId: UUID): List<DailyReport>


    fun update(
        reportId: UUID,
        whatDidIDo: String?,
        whatWillIDo: String?,
        blockers: String?,
        productiveHours: Double?,
        scheduleType: ScheduleType?,
        workLocation: WorkLocation?,
        attendedStandup: String?,  // ✅ Changed from Boolean? to String?
        missedReason: String?,  // ✅ Added new parameter
        isAbsent: Boolean? = null,
        isPrivate: Boolean? = null,
        absentReason: String? = null
    ): Boolean

    // Delete a report
    fun delete(reportId: UUID): Boolean

    // Delete all reports for an organization
    fun deleteByOrganization(organizationId: UUID): Int


    // Count reports for a user in a date range
    fun countByUserAndDateRange(userId: UUID, startDate: LocalDate, endDate: LocalDate): Long


    // Count total reports for organization
    fun countByOrganization(organizationId: UUID): Long


    // Get average productive hours for a user
    fun getAverageProductiveHours(userId: UUID): Double


    // Get average productive hours for organization
    fun getOrganizationAverageProductiveHours(organizationId: UUID): Double
}