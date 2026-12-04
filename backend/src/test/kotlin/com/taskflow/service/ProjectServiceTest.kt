package com.taskflow.service

import com.taskflow.dto.request.CreateProjectRequest
import com.taskflow.exception.ResourceNotFoundException
import com.taskflow.model.Project
import com.taskflow.model.UserInfo
import com.taskflow.repository.ProjectRepository
import com.taskflow.repository.UserInfoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.Optional
import java.util.UUID

class ProjectServiceTest {
    private val ownerId = UUID.randomUUID()
    private val owner = UserInfo(id = ownerId, name = "Sam", email = "sam@example.com", password = "encoded")
    private val projectRepository = mockk<ProjectRepository>()
    private val userInfoRepository = mockk<UserInfoRepository>()
    private val service = ProjectService(projectRepository, userInfoRepository)

    @Test
    fun `create trims project fields and assigns the current owner`() {
        val savedProject = Project(
            id = UUID.randomUUID(),
            name = "Website",
            description = "Team tasks",
            owner = owner,
            createdAt = Instant.EPOCH
        )
        val projectToSave = slot<Project>()
        every { userInfoRepository.findById(ownerId) } returns Optional.of(owner)
        every { projectRepository.save(capture(projectToSave)) } returns savedProject

        val result = service.create(
            ownerId,
            CreateProjectRequest(name = "  Website  ", description = "  Team tasks  ")
        )

        assertEquals("Website", projectToSave.captured.name)
        assertEquals("Team tasks", projectToSave.captured.description)
        assertEquals(owner, projectToSave.captured.owner)
        assertEquals("Website", result.name)
        assertEquals(owner.name, result.owner.name)
    }

    @Test
    fun `create rejects a user that does not exist`() {
        every { userInfoRepository.findById(ownerId) } returns Optional.empty()

        assertThrows(ResourceNotFoundException::class.java) {
            service.create(ownerId, CreateProjectRequest(name = "Website"))
        }
    }
}
