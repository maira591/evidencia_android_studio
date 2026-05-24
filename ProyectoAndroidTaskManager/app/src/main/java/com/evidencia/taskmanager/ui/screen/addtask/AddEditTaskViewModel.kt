package com.evidencia.taskmanager.ui.screen.addtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import com.evidencia.taskmanager.domain.repository.TaskRepository
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddEditTaskUiState(
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val titleError: String? = null,
    val descriptionError: String? = null,
    val dueDateError: String? = null,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val taskId: Long = 0,
    val saveSuccess: Boolean = false
)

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
                    isCompleted = task.isCompleted,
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
        _uiState.value = _uiState.value.copy(
            description = description,
            descriptionError = null
        )
    }

    fun updatePriority(priority: Priority) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateDueDate(dueDate: Long?) {
        _uiState.value = _uiState.value.copy(
            dueDate = dueDate,
            dueDateError = null
        )
    }

    fun toggleCompletion() {
        _uiState.value = _uiState.value.copy(
            isCompleted = !_uiState.value.isCompleted
        )
    }

    fun saveTask() {
        val state = _uiState.value

        var titleError: String? = null
        var descriptionError: String? = null
        var dueDateError: String? = null

        if (state.title.isBlank()) {
            titleError = "El t\u00edtulo es obligatorio"
        } else if (state.title.trim().length > 100) {
            titleError = "El t\u00edtulo no puede exceder 100 caracteres"
        }

        if (state.description.length > 500) {
            descriptionError = "La descripci\u00f3n no puede exceder 500 caracteres"
        }

        if (state.dueDate != null && !state.isCompleted) {
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            if (state.dueDate < today) {
                dueDateError = "La fecha de vencimiento no puede estar en el pasado"
            }
        }

        if (titleError != null || descriptionError != null || dueDateError != null) {
            _uiState.value = state.copy(
                titleError = titleError,
                descriptionError = descriptionError,
                dueDateError = dueDateError
            )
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
                isCompleted = state.isCompleted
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
