// app/src/main/java/com/example/dailytaskmanager/domain/model/TaskPriority.kt
package com.example.dailytaskmanager.domain.model

enum class TaskPriority(
    val label: String
) {
    HIGH("High"),
    LOW("Low")
}