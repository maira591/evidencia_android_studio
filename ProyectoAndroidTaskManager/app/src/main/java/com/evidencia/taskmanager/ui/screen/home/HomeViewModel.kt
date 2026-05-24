package com.evidencia.taskmanager.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.evidencia.taskmanager.domain.model.Task
import com.evidencia.taskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Filtros disponibles para la lista de tareas.
 */
enum class TaskFilter(val displayName: String) {
    ALL("Todas"),
    PENDING("Pendientes"),
    COMPLETED("Completadas")
}

/**
 * Estado de la pantalla de inicio.
 */
data class HomeUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val searchQuery: String = "",
    val pendingCount: Int = 0,
    val completedCount: Int = 0
)

/**
 * ViewModel para la pantalla principal de lista de tareas.
 * Gestiona el estado de la lista, filtros y búsqueda.
 */
class HomeViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val _searchQuery = MutableStateFlow("")

    init {
        loadTasks()
        loadCounts()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            combine(
                _selectedFilter,
                _searchQuery,
                taskRepository.getAllTasks()
            ) { filter, query, allTasks ->
                val filtered = when (filter) {
                    TaskFilter.ALL -> allTasks
                    TaskFilter.PENDING -> allTasks.filter { !it.isCompleted }
                    TaskFilter.COMPLETED -> allTasks.filter { it.isCompleted }
                }

                val searched = if (query.isBlank()) filtered
                else filtered.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.description.contains(query, ignoreCase = true)
                }

                _uiState.value = _uiState.value.copy(
                    tasks = searched,
                    isLoading = false,
                    selectedFilter = filter,
                    searchQuery = query
                )
            }.collect {}
        }
    }

    private fun loadCounts() {
        viewModelScope.launch {
            val pending = taskRepository.getPendingTaskCount()
            val completed = taskRepository.getCompletedTaskCount()
            _uiState.value = _uiState.value.copy(
                pendingCount = pending,
                completedCount = completed
            )
        }
    }

    fun setFilter(filter: TaskFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTask(task.copy(isCompleted = !task.isCompleted))
            loadCounts()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
            loadCounts()
        }
    }

    /**
     * Factory para crear el HomeViewModel con dependencias.
     */
    class Factory(private val taskRepository: TaskRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(taskRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
