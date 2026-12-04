package com.taskflow.dto.response

data class ProjectSummary(
    val todo: Long,
    val inProgress: Long,
    val done: Long,
    val overdue: Long
)
