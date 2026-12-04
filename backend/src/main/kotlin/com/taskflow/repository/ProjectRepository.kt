package com.taskflow.repository

import com.taskflow.model.Project
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ProjectRepository : JpaRepository<Project, UUID> {
    fun findAllByOwnerIdOrderByCreatedAtDesc(ownerId: UUID): List<Project>
    fun findByIdAndOwnerId(id: UUID, ownerId: UUID): Project?
}
