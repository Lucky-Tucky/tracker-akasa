package com.taskflow.dto.request

import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.util.UUID

data class CreateTaskRequest(
    @field:NotBlank(message = "title is required")
    @field:Size(max = 120, message = "title must be at most 120 characters")
    val title: String,
    @field:Size(max = 2000, message = "description must be at most 2000 characters")
    val description: String? = null,
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
    val assigneeId: UUID? = null
)

data class UpdateTaskRequest(
    @field:NotBlank(message = "title is required")
    @field:Size(max = 120, message = "title must be at most 120 characters")
    val title: String,
    @field:Size(max = 2000, message = "description must be at most 2000 characters")
    val description: String? = null,
    val status: TaskStatus,
    val priority: TaskPriority,
    val dueDate: LocalDate? = null,
    val assigneeId: UUID? = null
)

data class UpdateTaskStatusRequest(val status: TaskStatus)
