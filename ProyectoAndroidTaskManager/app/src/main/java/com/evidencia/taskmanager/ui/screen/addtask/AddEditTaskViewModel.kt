package com.evidencia.taskmanager.ui.screen.addtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import com.evidencia.taskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado del formulario de tarea.
 */
data class AddEditTaskUiState(
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val titleError: String? = null,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val taskId: Long = 0,
    val saveSuccess: Boolean = false
)

/**
 * ViewModel para la pantalla de agregar/editar tarea.
 * Maneja la validación del formulario y la persistencia.
 */
class AddEditTaskViewModel(
    private val taskRepository: TaskRepository,
    private val taskId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditTaskUiState())
    val uiState: StateFlow<AddEditTaskUiState> = _uiState.asStateFlow()

    init {
        if (taskId != null && taskId > 0) {
            loadTask(taskId)
        }
    }

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(id)
            if (task != null) {
                _uiState.value = AddEditTaskUiState(
                    title = task.title,
                    description = task.description,
                    priority = task.priority,
                    dueDate = task.dueDate,
                    isEditing = true,
                    taskId = task.id
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            titleError = null
        )
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updatePriority(priority: Priority) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateDueDate(dueDate: Long?) {
        _uiState.value = _uiState.value.copy(dueDate = dueDate)
    }

    fun saveTask() {
        val state = _uiState.value

        // Validación
        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = "El título es obligatorio")
            return
        }

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val task = Task(
                id = if (state.isEditing) state.taskId else 0,
                title = state.title.trim(),
                description = state.description.trim(),
                priority = state.priority,
                dueDate = state.dueDate,
                isCompleted = false
            )

            if (state.isEditing) {
                taskRepository.updateTask(task)
            } else {
                taskRepository.saveTask(task)
            }

            _uiState.value = _uiState.value.copy(
                isSaving = false,
                saveSuccess = true
            )
        }
    }

    /**
     * Factory para crear el AddEditTaskViewModel con dependencias.
     */
    class Factory(
        private val taskRepository: TaskRepository,
        private val taskId: Long? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AddEditTaskViewModel::class.java)) {
                return AddEditTaskViewModel(taskRepository, taskId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
