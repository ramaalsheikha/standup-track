package com.standuptrack.app.report.repository.impl

import com.standuptrack.app.persistence.tables.DailyReportsTable
import com.standuptrack.app.report.domain.DailyReport
import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation
import com.standuptrack.app.report.repository.DailyReportRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class DailyReportRepositoryImpl : DailyReportRepository {

    override fun create(
        userId: UUID,
        organizationId: UUID,
        reportDate: LocalDate,
        whatDidIDo: String,
        whatWillIDo: String,
        blockers: String?,
        productiveHours: Double,
        scheduleType: ScheduleType,
        workLocation: WorkLocation,
        attendedStandup: String,
        missedReason: String?,
        isAbsent: Boolean,
        isPrivate: Boolean,
        absentReason: String?
    ): DailyReport = transaction {
        val id = UUID.randomUUID()
        val now = LocalDateTime.now()

        DailyReportsTable.insert {
            it[DailyReportsTable.id] = id
            it[DailyReportsTable.userId] = userId
            it[DailyReportsTable.organizationId] = organizationId
            it[DailyReportsTable.reportDate] = reportDate
            it[DailyReportsTable.whatDidIDo] = whatDidIDo
            it[DailyReportsTable.whatWillIDo] = whatWillIDo
            it[DailyReportsTable.blockers] = blockers
            it[DailyReportsTable.productiveHours] = productiveHours
            it[DailyReportsTable.scheduleType] = scheduleType
            it[DailyReportsTable.workLocation] = workLocation
            it[DailyReportsTable.attendedStandup] = attendedStandup
            it[DailyReportsTable.missedReason] = missedReason
            it[DailyReportsTable.isAbsent] = isAbsent
            it[DailyReportsTable.isPrivate] = isPrivate
            it[DailyReportsTable.absentReason] = absentReason
            it[submittedAt] = now
            it[updatedAt] = null
        }

        DailyReport(
            id = id,
            userId = userId,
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
            submittedAt = now,
            updatedAt = null
        )
    }

    override fun findById(reportId: UUID): DailyReport? = transaction {
        DailyReportsTable.selectAll()
            .where { DailyReportsTable.id eq reportId }
            .singleOrNull()
            ?.let { mapToReport(it) }
    }

    override fun findByUserAndDate(userId: UUID, reportDate: LocalDate): DailyReport? = transaction {
        DailyReportsTable.selectAll()
            .where {
                (DailyReportsTable.userId eq userId) and
                        (DailyReportsTable.reportDate eq reportDate)
            }
            .singleOrNull()
            ?.let { mapToReport(it) }
    }

    override fun findByUser(userId: UUID, limit: Int?, offset: Int?): List<DailyReport> = transaction {
        DailyReportsTable.selectAll()
            .where { DailyReportsTable.userId eq userId }
            .orderBy(DailyReportsTable.reportDate, SortOrder.DESC)
            .let { query ->
                var result = query
                limit?.let { result = result.limit(it, offset?.toLong() ?: 0) }
                result
            }
            .map { mapToReport(it) }
    }

    override fun findByOrganization(organizationId: UUID, limit: Int?, offset: Int?): List<DailyReport> = transaction {
        DailyReportsTable.selectAll()
            .where { DailyReportsTable.organizationId eq organizationId }
            .orderBy(DailyReportsTable.reportDate, SortOrder.DESC)
            .let { query ->
                var result = query
                limit?.let { result = result.limit(it, offset?.toLong() ?: 0) }
                result
            }
            .map { mapToReport(it) }
    }

    override fun findByDateRange(
        organizationId: UUID,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DailyReport> = transaction {
        DailyReportsTable.selectAll()
            .where {
                (DailyReportsTable.organizationId eq organizationId) and
                        (DailyReportsTable.reportDate greaterEq startDate) and
                        (DailyReportsTable.reportDate lessEq endDate)
            }
            .orderBy(DailyReportsTable.reportDate, SortOrder.DESC)
            .map { mapToReport(it) }
    }

    override fun findTodayReports(organizationId: UUID): List<DailyReport> = transaction {
        val today = LocalDate.now()
        DailyReportsTable.selectAll()
            .where {
                (DailyReportsTable.organizationId eq organizationId) and
                        (DailyReportsTable.reportDate eq today)
            }
            .map { mapToReport(it) }
    }


    override fun update(
        reportId: UUID,
        whatDidIDo: String?,
        whatWillIDo: String?,
        blockers: String?,
        productiveHours: Double?,
        scheduleType: ScheduleType?,
        workLocation: WorkLocation?,
        attendedStandup: String?,
        missedReason: String?,
        isAbsent: Boolean?,
        isPrivate: Boolean?,
        absentReason: String?
    ): Boolean = transaction {
        DailyReportsTable.update({ DailyReportsTable.id eq reportId }) {
            whatDidIDo?.let { value -> it[DailyReportsTable.whatDidIDo] = value }
            whatWillIDo?.let { value -> it[DailyReportsTable.whatWillIDo] = value }
            if (blockers != null) it[DailyReportsTable.blockers] = blockers
            productiveHours?.let { value -> it[DailyReportsTable.productiveHours] = value }
            scheduleType?.let { value -> it[DailyReportsTable.scheduleType] = value }
            workLocation?.let { value -> it[DailyReportsTable.workLocation] = value }
            attendedStandup?.let { value -> it[DailyReportsTable.attendedStandup] = value }
            if (missedReason != null) it[DailyReportsTable.missedReason] = missedReason
            isAbsent?.let { value -> it[DailyReportsTable.isAbsent] = value }
            isPrivate?.let { value -> it[DailyReportsTable.isPrivate] = value }
            if (absentReason != null) it[DailyReportsTable.absentReason] = absentReason
            it[updatedAt] = LocalDateTime.now()
        } > 0
    }


    override fun delete(reportId: UUID): Boolean = transaction {
        DailyReportsTable.deleteWhere { id eq reportId } > 0
    }

    override fun deleteByOrganization(organizationId: UUID): Int = transaction {
        DailyReportsTable.deleteWhere { DailyReportsTable.organizationId eq organizationId }
    }

    override fun countByUserAndDateRange(userId: UUID, startDate: LocalDate, endDate: LocalDate): Long = transaction {
        DailyReportsTable.selectAll()
            .where {
                (DailyReportsTable.userId eq userId) and
                        (DailyReportsTable.reportDate greaterEq startDate) and
                        (DailyReportsTable.reportDate lessEq endDate)
            }
            .count()
    }

    override fun countByOrganization(organizationId: UUID): Long = transaction {
        DailyReportsTable.selectAll()
            .where { DailyReportsTable.organizationId eq organizationId }
            .count()
    }

    override fun getAverageProductiveHours(userId: UUID): Double = transaction {
        DailyReportsTable.select(DailyReportsTable.productiveHours.avg())
            .where { DailyReportsTable.userId eq userId }
            .singleOrNull()
            ?.let { resultRow ->
                resultRow[DailyReportsTable.productiveHours.avg()]?.toDouble()
            } ?: 0.0
    }

    override fun getOrganizationAverageProductiveHours(organizationId: UUID): Double = transaction {
        DailyReportsTable.select(DailyReportsTable.productiveHours.avg())
            .where { DailyReportsTable.organizationId eq organizationId }
            .singleOrNull()
            ?.let { resultRow ->
                resultRow[DailyReportsTable.productiveHours.avg()]?.toDouble()
            } ?: 0.0
    }

    private fun mapToReport(row: ResultRow) = DailyReport(
        id = row[DailyReportsTable.id],
        userId = row[DailyReportsTable.userId],
        organizationId = row[DailyReportsTable.organizationId],
        reportDate = row[DailyReportsTable.reportDate],
        whatDidIDo = row[DailyReportsTable.whatDidIDo],
        whatWillIDo = row[DailyReportsTable.whatWillIDo],
        blockers = row[DailyReportsTable.blockers],
        productiveHours = row[DailyReportsTable.productiveHours],
        scheduleType = row[DailyReportsTable.scheduleType],
        workLocation = row[DailyReportsTable.workLocation],
        attendedStandup = row[DailyReportsTable.attendedStandup],  // ✅ Now String
        missedReason = row[DailyReportsTable.missedReason],  // ✅ New field
        submittedAt = row[DailyReportsTable.submittedAt],
        updatedAt = row[DailyReportsTable.updatedAt]
    )
}