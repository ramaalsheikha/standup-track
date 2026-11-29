package com.standuptrack.app.organization.repository

import com.standuptrack.app.organization.domain.Organization
import java.util.UUID

interface OrganizationRepository {
    fun create(name: String): Organization
    fun findById(id: UUID): Organization?
    fun findByName(name: String): Organization?
    fun update(id: UUID, name: String): Boolean
    fun delete(id: UUID): Boolean
}