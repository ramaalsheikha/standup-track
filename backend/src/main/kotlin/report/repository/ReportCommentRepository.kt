package com.standuptrack.app.report.repository

import com.standuptrack.app.report.dto.ReportCommentResponse
import com.standuptrack.app.user.domain.Role
import java.util.UUID

interface ReportCommentRepository {
    fun addComment(reportId: UUID, userId: UUID, orgId: UUID, content: String): ReportCommentResponse
    fun getComments(reportId: UUID): List<ReportCommentResponse>
    fun deleteComment(commentId: UUID, userId: UUID, role: Role): Boolean
}
