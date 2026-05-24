package com.taskmanager.ui.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.TaskManagerApp
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la UI para la pantalla de detalle de tarea.
 */
data class TaskDetailUiState(
    val task: Task? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val message: String? = null
)

/**
 * ViewModel para la pantalla de detalle de tarea.
 * Carga una tarea por ID y maneja su eliminación.
 */
class TaskDetailViewModel(
    private val repository: TaskRepository,
    private val taskId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        loadTask()
    }

    private fun loadTask() {
        viewModelScope.launch {
            repository.getTaskById(taskId).collect { task ->
                _uiState.value = _uiState.value.copy(
                    task = task,
                    isLoading = false
                )
            }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            _uiState.value.task?.let { task ->
                repository.deleteTask(task)
                _uiState.value = _uiState.value.copy(
                    isDeleted = true,
                    message = "Tarea eliminada"
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    class Factory(private val taskId: Long) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = TaskManagerApp.instance.taskRepository
            return TaskDetailViewModel(repository, taskId) as T
        }
    }
}
