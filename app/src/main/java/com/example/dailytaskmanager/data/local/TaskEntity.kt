// app/src/main/java/com/example/dailytaskmanager/data/local/TaskEntity.kt
package com.example.dailytaskmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val title: String,
    val description: String,

    val createdAt: Long,
    val startAt: Long,
    val dueAt: Long?,
    val finishedAt: Long?,

    val priority: String,
    val status: String
)