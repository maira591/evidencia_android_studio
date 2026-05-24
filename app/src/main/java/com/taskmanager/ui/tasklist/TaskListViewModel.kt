package com.taskmanager.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.TaskManagerApp
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.data.db.entity.TaskType
import com.taskmanager.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/**
 * Estado de la UI para la pantalla de lista de tareas.
 */
data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val selectedStatusFilter: String = "Todas",
    val selectedTypeFilter: String = "Todas",
    val message: String? = null
)

/**
 * ViewModel para la pantalla principal de lista de tareas.
 * Maneja la carga, filtrado y acciones CRUD sobre las tareas.
 */
class TaskListViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    private val _statusFilter = MutableStateFlow("Todas")
    private val _typeFilter = MutableStateFlow("Todas")

    val statusOptions = listOf("Todas") + TaskStatus.all
    val typeOptions = listOf("Todas") + TaskType.all

    init {
        loadTasks()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadTasks() {
        viewModelScope.launch {
            combine(_statusFilter, _typeFilter) { status, type -> Pair(status, type) }
                .flatMapLatest { (status, type) ->
                    when {
                        status != "Todas" && type != "Todas" ->
                            repository.getTasksByStatusAndType(status, type)
                        status != "Todas" ->
                            repository.getTasksByStatus(status)
                        type != "Todas" ->
                            repository.getTasksByType(type)
                        else ->
                            repository.allTasks
                    }
                }
                .collect { tasks ->
                    _uiState.value = _uiState.value.copy(
                        tasks = tasks,
                        isLoading = false
                    )
                }
        }
    }

    fun setStatusFilter(status: String) {
        _statusFilter.value = status
        _uiState.value = _uiState.value.copy(selectedStatusFilter = status)
    }

    fun setTypeFilter(type: String) {
        _typeFilter.value = type
        _uiState.value = _uiState.value.copy(selectedTypeFilter = type)
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _uiState.value = _uiState.value.copy(message = "Tarea eliminada")
        }
    }

    fun toggleStatus(task: Task) {
        val nextStatus = TaskStatus.next(task.status)
        val updatedTask = task.copy(status = nextStatus)
        viewModelScope.launch {
            repository.updateTask(updatedTask)
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    /**
     * Factory para crear el ViewModel con dependencias manuales.
     */
    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = TaskManagerApp.instance.taskRepository
            return TaskListViewModel(repository) as T
        }
    }
}
