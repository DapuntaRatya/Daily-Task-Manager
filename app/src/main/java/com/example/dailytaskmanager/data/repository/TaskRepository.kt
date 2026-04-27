// app/src/main/java/com/example/dailytaskmanager/data/repository/TaskRepository.kt
package com.example.dailytaskmanager.data.repository

import com.example.dailytaskmanager.data.local.TaskDao
import com.example.dailytaskmanager.data.local.TaskEntity
import com.example.dailytaskmanager.domain.model.Task
import com.example.dailytaskmanager.domain.model.TaskPriority
import com.example.dailytaskmanager.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
    private val taskDao: TaskDao
) {

    fun observeTasks(): Flow<List<Task>> {
        return taskDao.observeTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(task.toEntity())
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTask(taskId)
    }

    suspend fun markTaskFinished(taskId: Long, isFinished: Boolean) {
        val newStatus = if (isFinished) {
            TaskStatus.DONE.name
        } else {
            TaskStatus.IN_PROGRESS.name
        }

        val finishedAt = if (isFinished) {
            System.currentTimeMillis()
        } else {
            null
        }

        taskDao.updateTaskStatus(
            taskId = taskId,
            status = newStatus,
            finishedAt = finishedAt
        )
    }

    private fun TaskEntity.toDomain(): Task {
        val parsedPriority = runCatching {
            TaskPriority.valueOf(priority)
        }.getOrDefault(TaskPriority.HIGH)

        val parsedStatus = runCatching {
            TaskStatus.valueOf(status)
        }.getOrDefault(TaskStatus.NOT_STARTED)

        val safeStatus = if (parsedStatus == TaskStatus.OVERDUE) {
            TaskStatus.NOT_STARTED
        } else {
            parsedStatus
        }

        return Task(
            id = id,
            title = title,
            description = description,
            createdAt = createdAt,
            startAt = startAt,
            dueAt = dueAt,
            finishedAt = finishedAt,
            priority = parsedPriority,
            status = safeStatus
        )
    }

    private fun Task.toEntity(): TaskEntity {
        val safeStatus = if (status == TaskStatus.OVERDUE) {
            TaskStatus.NOT_STARTED
        } else {
            status
        }

        return TaskEntity(
            id = id,
            title = title,
            description = description,
            createdAt = createdAt,
            startAt = startAt,
            dueAt = dueAt,
            finishedAt = finishedAt,
            priority = priority.name,
            status = safeStatus.name
        )
    }
}