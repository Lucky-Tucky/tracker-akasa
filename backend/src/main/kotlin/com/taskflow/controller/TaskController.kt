package com.taskflow.controller

import com.taskflow.dto.request.UpdateTaskRequest
import com.taskflow.dto.request.UpdateTaskStatusRequest
import com.taskflow.dto.response.TaskResponse
import com.taskflow.model.CustomUserDetail
import com.taskflow.service.TaskService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/tasks")
class TaskController(private val taskService: TaskService) {

    @PutMapping("/{taskId}")
    fun updateTask(
        @PathVariable taskId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @Valid @RequestBody request: UpdateTaskRequest
    ): TaskResponse = taskService.update(taskId, UUID.fromString(currentUser.userId), request)

    @PatchMapping("/{taskId}/status")
    fun updateTaskStatus(
        @PathVariable taskId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @Valid @RequestBody request: UpdateTaskStatusRequest
    ): TaskResponse = taskService.updateStatus(
        taskId,
        UUID.fromString(currentUser.userId),
        request.status
    )

    @DeleteMapping("/{taskId}")
    fun deleteTask(
        @PathVariable taskId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail
    ): ResponseEntity<Void> {
        taskService.delete(taskId, UUID.fromString(currentUser.userId))
        return ResponseEntity.noContent().build()
    }
}
