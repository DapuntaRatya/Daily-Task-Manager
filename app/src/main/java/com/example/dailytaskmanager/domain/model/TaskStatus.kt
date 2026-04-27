// app/src/main/java/com/example/dailytaskmanager/domain/model/TaskStatus.kt
package com.example.dailytaskmanager.domain.model

enum class TaskStatus(
    val label: String
) {
    NOT_STARTED("Belum Dimulai"),
    IN_PROGRESS("Proses"),
    DONE("Selesai"),
    OVERDUE("Terlewati");

    companion object {
        fun editableStatuses(): List<TaskStatus> {
            return listOf(
                NOT_STARTED,
                IN_PROGRESS,
                DONE
            )
        }
    }
}