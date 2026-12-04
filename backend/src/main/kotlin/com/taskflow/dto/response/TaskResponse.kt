package com.taskflow.dto.response

import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class AssigneeSummary(
    val id: UUID,
    val name: String,
    val email: String
)

data class TaskResponse(
    val id: UUID,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val priority: TaskPriority,
    val dueDate: LocalDate?,
    val assignee: AssigneeSummary?,
    val projectId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant,
    val overdue: Boolean
)
