package com.standuptrack.app.persistence.tables

import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime

object DailyReportsTable : Table("daily_reports") {
    val id = uuid("id").autoGenerate()
    val userId = uuid("user_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val organizationId = uuid("organization_id").references(OrganizationsTable.id, onDelete = ReferenceOption.CASCADE)
    val reportDate = date("report_date")
    val whatDidIDo = text("what_did_i_do")
    val whatWillIDo = text("what_will_i_do")
    val blockers = text("blockers").nullable()
    val productiveHours = double("productive_hours")
    val scheduleType = enumerationByName("schedule_type", 50, ScheduleType::class)
    val workLocation = enumerationByName("work_location", 50, WorkLocation::class)
    val attendedStandup = varchar("attended_standup", 50)  // ✅ Changed from bool to varchar
    val missedReason = text("missed_reason").nullable()  // ✅ Added new field
    val isAbsent = bool("is_absent").default(false)
    val isPrivate = bool("is_private").default(false)
    val absentReason = text("absent_reason").nullable()
    val submittedAt = datetime("submitted_at")
    val updatedAt = datetime("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)

    // Unique constraint: one report per user per day
    init {
        uniqueIndex(userId, reportDate)
    }
}