// app/src/main/java/com/example/dailytaskmanager/domain/model/Task.kt
package com.example.dailytaskmanager.domain.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String = "",

    val createdAt: Long,
    val startAt: Long,
    val dueAt: Long?,
    val finishedAt: Long?,

    val priority: TaskPriority = TaskPriority.HIGH,
    val status: TaskStatus = TaskStatus.NOT_STARTED
)