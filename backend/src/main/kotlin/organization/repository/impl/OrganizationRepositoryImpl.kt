package com.standuptrack.app.organization.repository.impl

import com.standuptrack.app.organization.domain.Organization
import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.persistence.tables.OrganizationsTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime
import java.util.UUID

class OrganizationRepositoryImpl : OrganizationRepository {

    override fun create(name: String): Organization = transaction {
        val id = UUID.randomUUID()
        OrganizationsTable.insert {
            it[OrganizationsTable.id] = id
            it[OrganizationsTable.name] = name
            it[createdAt] = LocalDateTime.now()
        }

        Organization(id, name, LocalDateTime.now())
    }

    override fun findById(id: UUID): Organization? = transaction {
        OrganizationsTable.selectAll()
            .where { OrganizationsTable.id eq id }
            .singleOrNull()
            ?.let { mapToOrganization(it) }
    }

    override fun findByName(name: String): Organization? = transaction {
        OrganizationsTable.selectAll()
            .where { OrganizationsTable.name eq name }
            .singleOrNull()
            ?.let { mapToOrganization(it) }
    }

    override fun update(id: UUID, name: String): Boolean = transaction {
        OrganizationsTable.update({ OrganizationsTable.id eq id }) {
            it[OrganizationsTable.name] = name
        } > 0
    }

    override fun delete(id: UUID): Boolean = transaction {
        // Check if organization exists
        val orgExists = OrganizationsTable.selectAll()
            .where { OrganizationsTable.id eq id }
            .count() > 0

        if (!orgExists) {
            return@transaction false
        }

        // Delete the organization
        val deletedRows = OrganizationsTable.deleteWhere { OrganizationsTable.id eq id }
        deletedRows > 0
    }

    private fun mapToOrganization(row: ResultRow) = Organization(
        id = row[OrganizationsTable.id],
        name = row[OrganizationsTable.name],
        createdAt = row[OrganizationsTable.createdAt]
    )
}