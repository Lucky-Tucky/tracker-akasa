package com.taskflow.service

import com.taskflow.dto.request.CreateProjectRequest
import com.taskflow.dto.response.ProjectResponse
import com.taskflow.dto.response.UserSummary
import com.taskflow.exception.ResourceNotFoundException
import com.taskflow.model.Project
import com.taskflow.repository.ProjectRepository
import com.taskflow.repository.UserInfoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val userInfoRepository: UserInfoRepository
) {
    @Transactional(readOnly = true)
    fun listMine(ownerId: UUID): List<ProjectResponse> =
        projectRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).map(::toResponse)

    @Transactional
    fun create(ownerId: UUID, request: CreateProjectRequest): ProjectResponse {
        val owner = userInfoRepository.findById(ownerId).orElseThrow {
            ResourceNotFoundException("User", ownerId)
        }
        val project = projectRepository.save(
            Project(
                name = request.name.trim(),
                description = request.description?.trim()?.ifBlank { null },
                owner = owner
            )
        )
        return toResponse(project)
    }

    private fun toResponse(project: Project): ProjectResponse = ProjectResponse(
        id = requireNotNull(project.id),
        name = project.name,
        description = project.description,
        owner = UserSummary(
            name = project.owner.name,
            email = project.owner.email
        ),
        createdAt = requireNotNull(project.createdAt) { "Project createdAt was not set by JPA auditing" }
    )
}
