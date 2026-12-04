package com.taskflow.web

import com.taskflow.dto.response.AuthResponse
import com.taskflow.dto.response.ProjectResponse
import com.taskflow.dto.response.ProjectSummary
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import java.util.UUID

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["spring.jwt.key=VGFza0Zsb3cgaW50ZWdyYXRpb24gdGVzdCBzaWduaW5nIGtleSBvbmx5OyBuZXZlciB1c2Ugb3V0c2lkZSB0ZXN0cw=="]
)
@ActiveProfiles("dev")
class TaskFlowIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `registered user can authenticate and create and list an owned project`() {
        val email = "taskflow-${UUID.randomUUID()}@example.com"
        val registration = restTemplate.postForEntity(
            "/auth/register",
            mapOf("name" to "Test User", "email" to email, "password" to "password123"),
            AuthResponse::class.java
        )

        assertEquals(HttpStatus.CREATED, registration.statusCode)
        val authResponse = requireNotNull(registration.body)
        assertFalse(authResponse.token.isBlank())
        assertEquals(email, authResponse.user.email)

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
            setBearerAuth(authResponse.token)
        }
        val createProject = restTemplate.exchange(
            "/projects",
            HttpMethod.POST,
            HttpEntity(mapOf("name" to "Integration project", "description" to "Created through HTTP"), headers),
            ProjectResponse::class.java
        )

        assertEquals(HttpStatus.CREATED, createProject.statusCode)
        assertEquals("Integration project", createProject.body?.name)

        val projects = restTemplate.exchange(
            "/projects",
            HttpMethod.GET,
            HttpEntity<Void>(headers),
            Array<ProjectResponse>::class.java
        )

        assertEquals(HttpStatus.OK, projects.statusCode)
        assertEquals("Integration project", requireNotNull(projects.body).single().name)
    }

    @Test
    fun `development profile seeds the documented demo account and project tasks`() {
        val login = restTemplate.postForEntity(
            "/auth/login",
            mapOf("email" to "demo@taskflow.local", "password" to "TaskFlowDemo!23"),
            AuthResponse::class.java
        )

        assertEquals(HttpStatus.OK, login.statusCode)
        val headers = HttpHeaders().apply { setBearerAuth(requireNotNull(login.body).token) }
        val projects = restTemplate.exchange(
            "/projects",
            HttpMethod.GET,
            HttpEntity<Void>(headers),
            Array<ProjectResponse>::class.java
        )
        val demoProject = requireNotNull(projects.body).single { it.name == "Website Launch" }
        val summary = restTemplate.exchange(
            "/projects/${demoProject.id}/summary",
            HttpMethod.GET,
            HttpEntity<Void>(headers),
            ProjectSummary::class.java
        )

        assertEquals(ProjectSummary(todo = 1, inProgress = 1, done = 1, overdue = 0), summary.body)
    }

    @Test
    fun `project endpoints reject requests without a JWT`() {
        val response = restTemplate.getForEntity("/projects", String::class.java)

        assertTrue(response.statusCode.is4xxClientError)
    }
}
