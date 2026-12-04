package com.taskflow.config

import com.taskflow.model.Project
import com.taskflow.model.Task
import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import com.taskflow.model.UserInfo
import com.taskflow.repository.ProjectRepository
import com.taskflow.repository.TaskRepository
import com.taskflow.repository.UserInfoRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
@Profile("dev")
class DevelopmentDataSeeder(
    private val userInfoRepository: UserInfoRepository,
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val passwordEncoder: PasswordEncoder
) : ApplicationRunner {

    @Transactional
    override fun run(args: ApplicationArguments) {
        if (userInfoRepository.findByEmail(DEMO_EMAIL) != null) return

        val demoUser = userInfoRepository.save(
            UserInfo(
                name = "Demo User",
                email = DEMO_EMAIL,
                password = passwordEncoder.encode(DEMO_PASSWORD)
            )
        )
        val project = projectRepository.save(
            Project(
                name = "Website Launch",
                description = "A sample project to explore the TaskFlow board.",
                owner = demoUser
            )
        )

        taskRepository.saveAll(
            listOf(
                Task(
                    title = "Review launch checklist",
                    description = "Confirm the launch requirements with the team.",
                    status = TaskStatus.TODO,
                    priority = TaskPriority.HIGH,
                    dueDate = LocalDate.now().plusDays(3),
                    project = project
                ),
                Task(
                    title = "Build landing page",
                    description = "Finish the responsive landing page implementation.",
                    status = TaskStatus.IN_PROGRESS,
                    priority = TaskPriority.MEDIUM,
                    dueDate = LocalDate.now().plusDays(7),
                    project = project
                ),
                Task(
                    title = "Set up project workspace",
                    description = "Create the initial project structure and tooling.",
                    status = TaskStatus.DONE,
                    priority = TaskPriority.LOW,
                    dueDate = LocalDate.now().minusDays(1),
                    project = project
                )
            )
        )
    }

    private companion object {
        const val DEMO_EMAIL = "demo@taskflow.local"
        const val DEMO_PASSWORD = "TaskFlowDemo!23"
    }
}
