package com.taskmanager.ui.taskform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.TaskManagerApp
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskPriority
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.data.db.entity.TaskType
import com.taskmanager.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado del formulario de tarea.
 */
data class TaskFormUiState(
    val title: String = "",
    val description: String = "",
    val type: String = TaskType.OTHER,
    val priority: String = TaskPriority.MEDIUM,
    val status: String = TaskStatus.PENDING,
    val dueDate: Long = 0L,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val message: String? = null
)

/**
 * ViewModel para el formulario de creación/edición de tareas.
 */
class TaskFormViewModel(
    private val repository: TaskRepository,
    private val taskId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskFormUiState())
    val uiState: StateFlow<TaskFormUiState> = _uiState.asStateFlow()

    val typeOptions = TaskType.all
    val priorityOptions = TaskPriority.all
    val statusOptions = TaskStatus.all

    init {
        if (taskId != null && taskId > 0) {
            loadTask(taskId)
        }
    }

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.getTaskById(id).collect { task ->
                if (task != null) {
                    _uiState.value = TaskFormUiState(
                        title = task.title,
                        description = task.description,
                        type = task.type,
                        priority = task.priority,
                        status = task.status,
                        dueDate = task.dueDate,
                        isEditMode = true,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, titleError = null)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateType(type: String) {
        _uiState.value = _uiState.value.copy(type = type)
    }

    fun updatePriority(priority: String) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateStatus(status: String) {
        _uiState.value = _uiState.value.copy(status = status)
    }

    fun updateDueDate(timestamp: Long) {
        _uiState.value = _uiState.value.copy(dueDate = timestamp)
    }

    fun saveTask() {
        val state = _uiState.value

        // Validar título
        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = "El título es requerido")
            return
        }

        viewModelScope.launch {
            val task = Task(
                id = if (state.isEditMode) taskId ?: 0 else 0,
                title = state.title.trim(),
                description = state.description.trim(),
                type = state.type,
                priority = state.priority,
                status = state.status,
                dueDate = state.dueDate,
                createdAt = if (state.isEditMode) System.currentTimeMillis() else System.currentTimeMillis()
            )

            if (state.isEditMode) {
                repository.updateTask(task)
                _uiState.value = state.copy(isSaved = true, message = "Tarea actualizada exitosamente")
            } else {
                repository.insertTask(task)
                _uiState.value = state.copy(isSaved = true, message = "Tarea creada exitosamente")
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    class Factory(private val taskId: Long?) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = TaskManagerApp.instance.taskRepository
            return TaskFormViewModel(repository, taskId) as T
        }
    }
}
