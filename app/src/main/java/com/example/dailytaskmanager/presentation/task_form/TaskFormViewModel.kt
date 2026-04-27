// app/src/main/java/com/example/dailytaskmanager/presentation/task_form/TaskFormViewModel.kt
package com.example.dailytaskmanager.presentation.task_form

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailytaskmanager.data.local.TaskDatabase
import com.example.dailytaskmanager.data.repository.TaskRepository
import com.example.dailytaskmanager.domain.model.Task
import com.example.dailytaskmanager.domain.model.TaskPriority
import com.example.dailytaskmanager.domain.model.TaskStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskFormUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,

    val taskId: Long? = null,
    val title: String = "",
    val description: String = "",

    val createdAt: Long = System.currentTimeMillis(),
    val startAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val finishedAt: Long? = null,

    val priority: TaskPriority = TaskPriority.HIGH,
    val status: TaskStatus = TaskStatus.NOT_STARTED,

    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

class TaskFormViewModel(
    application: Application,
    private val taskId: Long?
) : AndroidViewModel(application) {

    private val repository: TaskRepository

    private val _uiState = MutableStateFlow(
        TaskFormUiState(
            isEditMode = taskId != null,
            taskId = taskId
        )
    )

    val uiState: StateFlow<TaskFormUiState> = _uiState

    init {
        val database = TaskDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())

        if (taskId != null) {
            loadTask(taskId)
        }
    }

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }

            val task = repository.getTaskById(id)

            if (task == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Task tidak ditemukan."
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    taskId = task.id,
                    title = task.title,
                    description = task.description,
                    createdAt = task.createdAt,
                    startAt = task.startAt,
                    dueAt = task.dueAt,
                    finishedAt = task.finishedAt,
                    priority = task.priority,
                    status = task.status
                )
            }
        }
    }

    fun setTitle(value: String) {
        _uiState.update {
            it.copy(
                title = value,
                errorMessage = null
            )
        }
    }

    fun setDescription(value: String) {
        _uiState.update {
            it.copy(description = value)
        }
    }

    fun setStartAt(value: Long) {
        _uiState.update {
            it.copy(startAt = value)
        }
    }

    fun setDueAt(value: Long?) {
        _uiState.update {
            it.copy(dueAt = value)
        }
    }

    fun setPriority(value: TaskPriority) {
        _uiState.update {
            it.copy(priority = value)
        }
    }

    fun setStatus(value: TaskStatus) {
        val safeStatus = if (value == TaskStatus.OVERDUE) {
            TaskStatus.NOT_STARTED
        } else {
            value
        }

        _uiState.update {
            it.copy(status = safeStatus)
        }
    }

    fun createTask() {
        val state = _uiState.value

        if (state.title.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Judul task tidak boleh kosong.")
            }
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()

            val safeStatus = if (state.status == TaskStatus.OVERDUE) {
                TaskStatus.NOT_STARTED
            } else {
                state.status
            }

            val finishedAt = if (safeStatus == TaskStatus.DONE) {
                now
            } else {
                null
            }

            val task = Task(
                title = state.title.trim(),
                description = state.description.trim(),
                createdAt = now,
                startAt = state.startAt,
                dueAt = state.dueAt,
                finishedAt = finishedAt,
                priority = state.priority,
                status = safeStatus
            )

            repository.insertTask(task)

            _uiState.update {
                it.copy(isSaved = true)
            }
        }
    }

    fun updateTask() {
        val state = _uiState.value
        val id = state.taskId

        if (id == null) {
            _uiState.update {
                it.copy(errorMessage = "Task tidak valid.")
            }
            return
        }

        if (state.title.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Judul task tidak boleh kosong.")
            }
            return
        }

        viewModelScope.launch {
            val safeStatus = if (state.status == TaskStatus.OVERDUE) {
                TaskStatus.NOT_STARTED
            } else {
                state.status
            }

            val newFinishedAt = if (safeStatus == TaskStatus.DONE) {
                state.finishedAt ?: System.currentTimeMillis()
            } else {
                null
            }

            val updatedTask = Task(
                id = id,
                title = state.title.trim(),
                description = state.description.trim(),
                createdAt = state.createdAt,
                startAt = state.startAt,
                dueAt = state.dueAt,
                finishedAt = newFinishedAt,
                priority = state.priority,
                status = safeStatus
            )

            repository.updateTask(updatedTask)

            _uiState.update {
                it.copy(isSaved = true)
            }
        }
    }

    fun deleteTask() {
        val id = _uiState.value.taskId ?: return

        viewModelScope.launch {
            repository.deleteTask(id)

            _uiState.update {
                it.copy(isDeleted = true)
            }
        }
    }

    class Factory(
        private val application: Application,
        private val taskId: Long?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaskFormViewModel(
                application = application,
                taskId = taskId
            ) as T
        }
    }
}