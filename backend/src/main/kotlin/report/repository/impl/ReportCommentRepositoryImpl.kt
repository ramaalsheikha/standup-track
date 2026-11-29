package com.standuptrack.app.report.repository.impl

import com.standuptrack.app.persistence.tables.ReportCommentsTable
import com.standuptrack.app.persistence.tables.UsersTable
import com.standuptrack.app.report.dto.ReportCommentResponse
import com.standuptrack.app.report.repository.ReportCommentRepository
import com.standuptrack.app.user.domain.Role
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class ReportCommentRepositoryImpl : ReportCommentRepository {

    override fun addComment(reportId: UUID, userId: UUID, orgId: UUID, content: String): ReportCommentResponse = transaction {
        val commentId = UUID.randomUUID()
        val now = LocalDateTime.now()

        ReportCommentsTable.insert {
            it[ReportCommentsTable.id] = commentId
            it[ReportCommentsTable.reportId] = reportId
            it[ReportCommentsTable.userId] = userId
            it[ReportCommentsTable.organizationId] = orgId
            it[ReportCommentsTable.content] = content
            it[ReportCommentsTable.createdAt] = now
        }

        val user = UsersTable.selectAll()
            .where { UsersTable.id eq userId }
            .single()

        ReportCommentResponse(
            id = commentId,
            reportId = reportId,
            userId = userId,
            userName = user[UsersTable.name],
            userRole = user[UsersTable.role],
            content = content,
            createdAt = now
        )
    }

    override fun getComments(reportId: UUID): List<ReportCommentResponse> = transaction {
        (ReportCommentsTable innerJoin UsersTable)
            .selectAll()
            .where { ReportCommentsTable.reportId eq reportId }
            .orderBy(ReportCommentsTable.createdAt, SortOrder.ASC)
            .map { row ->
                ReportCommentResponse(
                    id = row[ReportCommentsTable.id],
                    reportId = row[ReportCommentsTable.reportId],
                    userId = row[ReportCommentsTable.userId],
                    userName = row[UsersTable.name],
                    userRole = row[UsersTable.role],
                    content = row[ReportCommentsTable.content],
                    createdAt = row[ReportCommentsTable.createdAt]
                )
            }
    }

    override fun deleteComment(commentId: UUID, userId: UUID, role: Role): Boolean = transaction {
        val canDelete = role == Role.OWNER || role == Role.TEAM_LEAD ||
            ReportCommentsTable.selectAll()
                .where { (ReportCommentsTable.id eq commentId) and (ReportCommentsTable.userId eq userId) }
                .count() > 0

        if (!canDelete) return@transaction false

        ReportCommentsTable.deleteWhere { ReportCommentsTable.id eq commentId } > 0
    }
}
