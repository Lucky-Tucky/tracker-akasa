package com.taskflow.service

import com.taskflow.dto.request.CreateTaskRequest
import com.taskflow.dto.request.UpdateTaskRequest
import com.taskflow.dto.response.ProjectSummary
import com.taskflow.dto.response.TaskResponse
import com.taskflow.exception.FieldValidationException
import com.taskflow.exception.ResourceNotFoundException
import com.taskflow.model.Project
import com.taskflow.model.Task
import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import com.taskflow.repository.ProjectRepository
import com.taskflow.repository.TaskRepository
import com.taskflow.repository.UserInfoRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
class TaskService(
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val userInfoRepository: UserInfoRepository,
    private val taskMapper: TaskMapper
) {
    @Transactional(readOnly = true)
    fun listForProject(
        projectId: UUID,
        ownerId: UUID,
        status: TaskStatus?,
        priority: TaskPriority?,
        assigneeId: UUID?,
        sort: String,
        page: Int,
        size: Int
    ): Page<TaskResponse> {
        if (page < 0) throw IllegalArgumentException("page must be zero or greater")
        if (size !in 1..100) throw IllegalArgumentException("size must be between 1 and 100")

        requireOwnedProject(projectId, ownerId)
        val sorting = when (sort.lowercase()) {
            "duedate", "due_date" -> Sort.by(
                Sort.Order.asc("dueDate").nullsLast(),
                Sort.Order.desc("createdAt")
            )
            "priority" -> Sort.by(
                Sort.Order.asc("priorityRank"),
                Sort.Order.asc("dueDate").nullsLast(),
                Sort.Order.desc("createdAt")
            )
            else -> throw IllegalArgumentException("sort must be 'dueDate' or 'priority'")
        }

        return taskRepository.findTasksForOwnedProject(
            projectId = projectId,
            ownerId = ownerId,
            status = status,
            priority = priority,
            assigneeId = assigneeId,
            pageable = PageRequest.of(page, size, sorting)
        ).map { task -> taskMapper.toResponse(task) }
    }

    @Transactional
    fun create(projectId: UUID, ownerId: UUID, request: CreateTaskRequest): TaskResponse {
        val project = requireOwnedProject(projectId, ownerId)
        validateCreateDueDate(request.dueDate)
        val assignee = request.assigneeId?.let { userId ->
            userInfoRepository.findById(userId).orElseThrow {
                ResourceNotFoundException("User", userId)
            }
        }
        val saved = taskRepository.saveAndFlush(
            Task(
                title = request.title.trim(),
                description = request.description?.trim()?.ifBlank { null },
                status = request.status,
                priority = request.priority,
                dueDate = request.dueDate,
                assignee = assignee,
                project = project
            )
        )
        return taskMapper.toResponse(saved)
    }

    @Transactional
    fun update(taskId: UUID, ownerId: UUID, request: UpdateTaskRequest): TaskResponse {
        val task = requireOwnedTask(taskId, ownerId)
        task.title = request.title.trim()
        task.description = request.description?.trim()?.ifBlank { null }
        task.status = request.status
        task.priority = request.priority
        task.dueDate = request.dueDate
        task.assignee = request.assigneeId?.let { userId ->
            userInfoRepository.findById(userId).orElseThrow {
                ResourceNotFoundException("User", userId)
            }
        }
        return taskMapper.toResponse(taskRepository.saveAndFlush(task))
    }

    @Transactional
    fun updateStatus(taskId: UUID, ownerId: UUID, status: TaskStatus): TaskResponse {
        val task = requireOwnedTask(taskId, ownerId)
        task.status = status
        return taskMapper.toResponse(taskRepository.saveAndFlush(task))
    }

    @Transactional
    fun delete(taskId: UUID, ownerId: UUID) {
        taskRepository.delete(requireOwnedTask(taskId, ownerId))
    }

    @Transactional(readOnly = true)
    fun summary(projectId: UUID, ownerId: UUID): ProjectSummary {
        requireOwnedProject(projectId, ownerId)
        return ProjectSummary(
            todo = taskRepository.countByStatusForOwnedProject(projectId, ownerId, TaskStatus.TODO),
            inProgress = taskRepository.countByStatusForOwnedProject(projectId, ownerId, TaskStatus.IN_PROGRESS),
            done = taskRepository.countByStatusForOwnedProject(projectId, ownerId, TaskStatus.DONE),
            overdue = taskRepository.countOverdueForOwnedProject(
                projectId = projectId,
                ownerId = ownerId,
                done = TaskStatus.DONE,
                today = LocalDate.now()
            )
        )
    }

    private fun requireOwnedProject(projectId: UUID, ownerId: UUID): Project =
        projectRepository.findByIdAndOwnerId(projectId, ownerId)
            ?: throw ResourceNotFoundException("Project", projectId)

    private fun requireOwnedTask(taskId: UUID, ownerId: UUID): Task =
        taskRepository.findTaskForOwner(taskId, ownerId)
            ?: throw ResourceNotFoundException("Task", taskId)

    private fun validateCreateDueDate(dueDate: LocalDate?) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw FieldValidationException("dueDate", "dueDate must not be in the past")
        }
    }
}
