package com.taskflow.service

import com.taskflow.dto.response.AssigneeSummary
import com.taskflow.dto.response.TaskResponse
import com.taskflow.model.Task
import com.taskflow.model.TaskStatus
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class TaskMapper {
    fun toResponse(task: Task, today: LocalDate = LocalDate.now()): TaskResponse = TaskResponse(
        id = requireNotNull(task.id),
        title = task.title,
        description = task.description,
        status = task.status,
        priority = task.priority,
        dueDate = task.dueDate,
        assignee = task.assignee?.let { user ->
            AssigneeSummary(
                id = requireNotNull(user.id),
                name = user.name,
                email = user.email
            )
        },
        projectId = requireNotNull(task.project.id),
        createdAt = requireNotNull(task.createdAt),
        updatedAt = requireNotNull(task.updatedAt),
        overdue = task.status != TaskStatus.DONE && task.dueDate?.isBefore(today) == true
    )
}
