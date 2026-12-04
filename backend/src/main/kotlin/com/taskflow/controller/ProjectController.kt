package com.taskflow.controller

import com.taskflow.dto.request.CreateProjectRequest
import com.taskflow.dto.response.ProjectResponse
import com.taskflow.model.CustomUserDetail
import com.taskflow.service.ProjectService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/projects")
class ProjectController(private val projectService: ProjectService) {

    @GetMapping
    fun listProjects(@AuthenticationPrincipal currentUser: CustomUserDetail): List<ProjectResponse> =
        projectService.listMine(UUID.fromString(currentUser.userId))

    @PostMapping
    fun createProject(
        @AuthenticationPrincipal currentUser: CustomUserDetail,
        @Valid @RequestBody request: CreateProjectRequest
    ): ResponseEntity<ProjectResponse> = ResponseEntity.status(HttpStatus.CREATED)
        .body(projectService.create(UUID.fromString(currentUser.userId), request))
}
