package com.taskflow.service

import com.taskflow.dto.request.CreateTaskRequest
import com.taskflow.dto.response.TaskResponse
import com.taskflow.exception.FieldValidationException
import com.taskflow.exception.ResourceNotFoundException
import com.taskflow.model.Project
import com.taskflow.model.Task
import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import com.taskflow.model.UserInfo
import com.taskflow.repository.ProjectRepository
import com.taskflow.repository.TaskRepository
import com.taskflow.repository.UserInfoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class TaskServiceTest {
    private val ownerId = UUID.randomUUID()
    private val projectId = UUID.randomUUID()
    private val taskId = UUID.randomUUID()
    private val owner = UserInfo(id = ownerId, name = "Sam", email = "sam@example.com", password = "encoded")
    private val project = Project(id = projectId, name = "TaskFlow", owner = owner, createdAt = Instant.EPOCH)
    private val projectRepository = mockk<ProjectRepository>()
    private val taskRepository = mockk<TaskRepository>()
    private val userInfoRepository = mockk<UserInfoRepository>()
    private val taskMapper = mockk<TaskMapper>()
    private val service = TaskService(projectRepository, taskRepository, userInfoRepository, taskMapper)

    @Test
    fun `list applies owner filters pagination and due date sorting`() {
        val task = sampleTask()
        val response = sampleResponse(task)
        val pageable = slot<Pageable>()
        every { projectRepository.findByIdAndOwnerId(projectId, ownerId) } returns project
        every {
            taskRepository.findTasksForOwnedProject(
                projectId,
                ownerId,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                capture(pageable)
            )
        } returns PageImpl(listOf(task))
        every { taskMapper.toResponse(task) } returns response

        val result = service.listForProject(
            projectId = projectId,
            ownerId = ownerId,
            status = TaskStatus.TODO,
            priority = TaskPriority.HIGH,
            assigneeId = null,
            sort = "dueDate",
            page = 2,
            size = 5
        )

        assertEquals(listOf(response), result.content)
        assertEquals(2, pageable.captured.pageNumber)
        assertEquals(5, pageable.captured.pageSize)
        assertEquals(Sort.NullHandling.NULLS_LAST, pageable.captured.sort.toList().first().nullHandling)
        verify(exactly = 1) { projectRepository.findByIdAndOwnerId(projectId, ownerId) }
    }

    @Test
    fun `create trims fields and saves task under an owned project`() {
        val savedTask = sampleTask()
        val response = sampleResponse(savedTask)
        val taskToSave = slot<Task>()
        every { projectRepository.findByIdAndOwnerId(projectId, ownerId) } returns project
        every { taskRepository.saveAndFlush(capture(taskToSave)) } returns savedTask
        every { taskMapper.toResponse(savedTask) } returns response

        val result = service.create(
            projectId = projectId,
            ownerId = ownerId,
            request = CreateTaskRequest(
                title = "  Add service tests  ",
                description = "   ",
                priority = TaskPriority.HIGH
            )
        )

        assertEquals("Add service tests", taskToSave.captured.title)
        assertEquals(null, taskToSave.captured.description)
        assertEquals(TaskPriority.HIGH, taskToSave.captured.priority)
        assertEquals(project, taskToSave.captured.project)
        assertEquals(response, result)
    }

    @Test
    fun `create rejects a due date in the past`() {
        every { projectRepository.findByIdAndOwnerId(projectId, ownerId) } returns project

        assertThrows(FieldValidationException::class.java) {
            service.create(
                projectId = projectId,
                ownerId = ownerId,
                request = CreateTaskRequest(
                    title = "Past due",
                    dueDate = LocalDate.now().minusDays(1)
                )
            )
        }

        verify(exactly = 0) { taskRepository.saveAndFlush(any()) }
    }

    @Test
    fun `status update only changes an owned task`() {
        val task = sampleTask()
        val response = sampleResponse(task).copy(status = TaskStatus.DONE)
        every { taskRepository.findTaskForOwner(taskId, ownerId) } returns task
        every { taskRepository.saveAndFlush(task) } returns task
        every { taskMapper.toResponse(task) } returns response

        val result = service.updateStatus(taskId, ownerId, TaskStatus.DONE)

        assertEquals(TaskStatus.DONE, task.status)
        assertEquals(response, result)
        verify(exactly = 1) { taskRepository.findTaskForOwner(taskId, ownerId) }
    }

    @Test
    fun `status update reports tasks outside the owner scope as not found`() {
        every { taskRepository.findTaskForOwner(taskId, ownerId) } returns null

        assertThrows(ResourceNotFoundException::class.java) {
            service.updateStatus(taskId, ownerId, TaskStatus.DONE)
        }

        verify(exactly = 0) { taskRepository.saveAndFlush(any()) }
    }

    private fun sampleTask() = Task(
        id = taskId,
        title = "Add service tests",
        status = TaskStatus.TODO,
        priority = TaskPriority.MEDIUM,
        project = project,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun sampleResponse(task: Task) = TaskResponse(
        id = taskId,
        title = task.title,
        description = task.description,
        status = task.status,
        priority = task.priority,
        dueDate = task.dueDate,
        assignee = null,
        projectId = projectId,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
        overdue = false
    )
}
