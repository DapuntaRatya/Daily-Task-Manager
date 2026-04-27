// app/src/main/java/com/example/dailytaskmanager/presentation/task_list/TaskListViewModel.kt
package com.example.dailytaskmanager.presentation.task_list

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
import com.example.dailytaskmanager.domain.util.TaskStatusResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TaskSortType(
    val label: String
) {
    TITLE("Judul"),
    CREATED_AT("Created Time"),
    DUE_AT("Due Time"),
    FINISHED_AT("Finished Time")
}

data class TaskFilterState(
    val searchQuery: String = "",
    val statusFilters: Set<TaskStatus> = TaskStatus.values().toSet(),
    val priorityFilters: Set<TaskPriority> = TaskPriority.values().toSet(),
    val sortType: TaskSortType = TaskSortType.DUE_AT,
    val sortAscending: Boolean = true
)

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val statusFilters: Set<TaskStatus> = TaskStatus.values().toSet(),
    val priorityFilters: Set<TaskPriority> = TaskPriority.values().toSet(),
    val sortType: TaskSortType = TaskSortType.DUE_AT,
    val sortAscending: Boolean = true,
    val nowMillis: Long = System.currentTimeMillis(),
    val totalCount: Int = 0,
    val visibleCount: Int = 0
)

class TaskListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: TaskRepository

    private val searchQuery = MutableStateFlow("")
    private val statusFilters = MutableStateFlow(TaskStatus.values().toSet())
    private val priorityFilters = MutableStateFlow(TaskPriority.values().toSet())
    private val sortType = MutableStateFlow(TaskSortType.DUE_AT)
    private val sortAscending = MutableStateFlow(true)
    private val nowMillis = MutableStateFlow(System.currentTimeMillis())

    private val filterState = combine(
        searchQuery,
        statusFilters,
        priorityFilters,
        sortType,
        sortAscending
    ) { query, statuses, priorities, sort, ascending ->
        TaskFilterState(
            searchQuery = query,
            statusFilters = statuses,
            priorityFilters = priorities,
            sortType = sort,
            sortAscending = ascending
        )
    }

    val uiState: StateFlow<TaskListUiState>

    init {
        val database = TaskDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())

        uiState = combine(
            repository.observeTasks(),
            filterState,
            nowMillis
        ) { tasks, filter, now ->
            val filteredTasks = tasks
                .filter { task ->
                    val displayStatus = TaskStatusResolver.resolve(
                        storedStatus = task.status,
                        dueAt = task.dueAt,
                        nowMillis = now
                    )

                    val matchesSearch = if (filter.searchQuery.isBlank()) {
                        true
                    } else {
                        val keyword = filter.searchQuery.trim()
                        task.title.contains(keyword, ignoreCase = true) ||
                                task.description.contains(keyword, ignoreCase = true)
                    }

                    val matchesStatus = displayStatus in filter.statusFilters
                    val matchesPriority = task.priority in filter.priorityFilters

                    matchesSearch && matchesStatus && matchesPriority
                }
                .sortTasks(
                    sortType = filter.sortType,
                    ascending = filter.sortAscending
                )

            TaskListUiState(
                tasks = filteredTasks,
                searchQuery = filter.searchQuery,
                statusFilters = filter.statusFilters,
                priorityFilters = filter.priorityFilters,
                sortType = filter.sortType,
                sortAscending = filter.sortAscending,
                nowMillis = now,
                totalCount = tasks.size,
                visibleCount = filteredTasks.size
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TaskListUiState()
        )

        startClockTicker()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                nowMillis.value = System.currentTimeMillis()
                delay(30_000)
            }
        }
    }

    fun setSearchQuery(value: String) {
        searchQuery.value = value
    }

    fun toggleStatusFilter(status: TaskStatus) {
        val current = statusFilters.value.toMutableSet()

        if (status in current) {
            current.remove(status)
        } else {
            current.add(status)
        }

        statusFilters.value = current
    }

    fun togglePriorityFilter(priority: TaskPriority) {
        val current = priorityFilters.value.toMutableSet()

        if (priority in current) {
            current.remove(priority)
        } else {
            current.add(priority)
        }

        priorityFilters.value = current
    }

    fun setSortType(value: TaskSortType) {
        sortType.value = value
    }

    fun setSortAscending(value: Boolean) {
        sortAscending.value = value
    }

    fun resetFilters() {
        searchQuery.value = ""
        statusFilters.value = TaskStatus.values().toSet()
        priorityFilters.value = TaskPriority.values().toSet()
        sortType.value = TaskSortType.DUE_AT
        sortAscending.value = true
    }

    fun setTaskFinished(taskId: Long, isFinished: Boolean) {
        viewModelScope.launch {
            repository.markTaskFinished(
                taskId = taskId,
                isFinished = isFinished
            )
        }
    }

    private fun List<Task>.sortTasks(
        sortType: TaskSortType,
        ascending: Boolean
    ): List<Task> {
        return when (sortType) {
            TaskSortType.TITLE -> {
                if (ascending) {
                    sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
                } else {
                    sortedWith(compareByDescending<Task> { it.title.lowercase() })
                }
            }

            TaskSortType.CREATED_AT -> {
                sortedWith(compareLong(ascending) { it.createdAt })
            }

            TaskSortType.DUE_AT -> {
                sortedWith(compareNullableLong(ascending) { it.dueAt })
            }

            TaskSortType.FINISHED_AT -> {
                sortedWith(compareNullableLong(ascending) { it.finishedAt })
            }
        }
    }

    private fun compareLong(
        ascending: Boolean,
        selector: (Task) -> Long
    ): Comparator<Task> {
        return Comparator { a, b ->
            val first = selector(a)
            val second = selector(b)

            if (ascending) {
                first.compareTo(second)
            } else {
                second.compareTo(first)
            }
        }
    }

    private fun compareNullableLong(
        ascending: Boolean,
        selector: (Task) -> Long?
    ): Comparator<Task> {
        return Comparator { a, b ->
            val first = selector(a)
            val second = selector(b)

            when {
                first == null && second == null -> 0
                first == null -> 1
                second == null -> -1
                ascending -> first.compareTo(second)
                else -> second.compareTo(first)
            }
        }
    }

    class Factory(
        private val application: Application
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaskListViewModel(application) as T
        }
    }
}