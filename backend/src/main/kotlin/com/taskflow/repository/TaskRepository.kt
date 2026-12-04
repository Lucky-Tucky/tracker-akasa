package com.taskflow.repository

import com.taskflow.model.Task
import com.taskflow.model.TaskPriority
import com.taskflow.model.TaskStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface TaskRepository : JpaRepository<Task, UUID> {
    @Query(
        value = """
            select t from Task t
            where t.project.id = :projectId
              and t.project.owner.id = :ownerId
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
              and (:assigneeId is null or t.assignee.id = :assigneeId)
        """,
        countQuery = """
            select count(t) from Task t
            where t.project.id = :projectId
              and t.project.owner.id = :ownerId
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
              and (:assigneeId is null or t.assignee.id = :assigneeId)
        """
    )
    fun findTasksForOwnedProject(
        @Param("projectId") projectId: UUID,
        @Param("ownerId") ownerId: UUID,
        @Param("status") status: TaskStatus?,
        @Param("priority") priority: TaskPriority?,
        @Param("assigneeId") assigneeId: UUID?,
        pageable: Pageable
    ): Page<Task>

    @Query("select t from Task t where t.id = :taskId and t.project.owner.id = :ownerId")
    fun findTaskForOwner(@Param("taskId") taskId: UUID, @Param("ownerId") ownerId: UUID): Task?

    @Query("select count(t) from Task t where t.project.id = :projectId and t.project.owner.id = :ownerId and t.status = :status")
    fun countByStatusForOwnedProject(
        @Param("projectId") projectId: UUID,
        @Param("ownerId") ownerId: UUID,
        @Param("status") status: TaskStatus
    ): Long

    @Query("select count(t) from Task t where t.project.id = :projectId and t.project.owner.id = :ownerId and t.status <> :done and t.dueDate < :today")
    fun countOverdueForOwnedProject(
        @Param("projectId") projectId: UUID,
        @Param("ownerId") ownerId: UUID,
        @Param("done") done: TaskStatus,
        @Param("today") today: LocalDate
    ): Long
}
