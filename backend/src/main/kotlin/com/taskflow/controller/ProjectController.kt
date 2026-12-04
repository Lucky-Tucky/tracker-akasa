package com.taskflow.controller

import com.taskflow.dto.request.CreateProjectRequest
import com.taskflow.dto.request.CreateTaskRequest
import com.taskflow.dto.response.ProjectResponse
import com.taskflow.dto.response.ProjectSummary
import com.taskflow.dto.response.TaskResponse
import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import com.taskflow.model.CustomUserDetail
import com.taskflow.service.ProjectService
import com.taskflow.service.TaskService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.data.domain.Page
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/projects")
class ProjectController(
    private val projectService: ProjectService,
    private val taskService: TaskService
) {

    @GetMapping
    fun listProjects(@AuthenticationPrincipal currentUser: CustomUserDetail): List<ProjectResponse> =
        projectService.listMine(UUID.fromString(currentUser.userId))

    @PostMapping
    fun createProject(
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @Valid @RequestBody request: CreateProjectRequest
    ): ResponseEntity<ProjectResponse> = ResponseEntity.status(HttpStatus.CREATED)
        .body(projectService.create(UUID.fromString(currentUser.userId), request))

    @GetMapping("/{projectId}/tasks")
    fun listTasks(
        @PathVariable projectId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @RequestParam(required = false) status: TaskStatus?,
        @RequestParam(required = false) priority: TaskPriority?,
        @RequestParam(required = false) assigneeId: UUID?,
        @RequestParam(defaultValue = "dueDate") sort: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): Page<TaskResponse> = taskService.listForProject(
        projectId = projectId,
        ownerId = UUID.fromString(currentUser.userId),
        status = status,
        priority = priority,
        assigneeId = assigneeId,
        sort = sort,
        page = page,
        size = size
    )

    @PostMapping("/{projectId}/tasks")
    fun createTask(
        @PathVariable projectId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @Valid @RequestBody request: CreateTaskRequest
    ): ResponseEntity<TaskResponse> = ResponseEntity.status(HttpStatus.CREATED)
        .body(taskService.create(projectId, UUID.fromString(currentUser.userId), request))

    @GetMapping("/{projectId}/summary")
    fun projectSummary(
        @PathVariable projectId: UUID,
        @AuthenticationPrincipal currentUser: CustomUserDetail
    ): ProjectSummary = taskService.summary(projectId, UUID.fromString(currentUser.userId))
}
