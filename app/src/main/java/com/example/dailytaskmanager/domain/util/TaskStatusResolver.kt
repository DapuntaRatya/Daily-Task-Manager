// app/src/main/java/com/example/dailytaskmanager/domain/util/TaskStatusResolver.kt
package com.example.dailytaskmanager.domain.util

import com.example.dailytaskmanager.domain.model.TaskStatus

object TaskStatusResolver {

    fun resolve(
        storedStatus: TaskStatus,
        dueAt: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): TaskStatus {
        if (storedStatus == TaskStatus.DONE) {
            return TaskStatus.DONE
        }

        if (dueAt != null && nowMillis > dueAt) {
            return TaskStatus.OVERDUE
        }

        return storedStatus
    }
}