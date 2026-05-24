package com.evidencia.taskmanager.data.repository

import com.evidencia.taskmanager.data.local.TaskDao
import com.evidencia.taskmanager.data.local.TaskEntity
import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import com.evidencia.taskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación del repositorio de tareas.
 * Mapea entre entidades de Room (TaskEntity) y modelos de dominio (Task).
 */
class TaskRepositoryImpl(private val taskDao: TaskDao) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>> {
        return taskDao.getTasksByStatus(isCompleted).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getTasksByPriority(priority: Priority): Flow<List<Task>> {
        return taskDao.getTasksByPriority(priority.name).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getTaskById(id: Long): Task? {
        return taskDao.getTaskById(id)?.toDomainModel()
    }

    override fun searchTasks(query: String): Flow<List<Task>> {
        return taskDao.searchTasks(query).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun saveTask(task: Task): Long {
        return taskDao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task.toEntity())
    }

    override suspend fun deleteTaskById(id: Long) {
        taskDao.deleteTaskById(id)
    }

    override suspend fun deleteAllTasks() {
        taskDao.deleteAllTasks()
    }

    override suspend fun getTaskCount(): Int = taskDao.getTaskCount()

    override suspend fun getPendingTaskCount(): Int = taskDao.getPendingTaskCount()

    override suspend fun getCompletedTaskCount(): Int = taskDao.getCompletedTaskCount()

    /**
     * Convierte una entidad de Room a un modelo de dominio.
     */
    private fun TaskEntity.toDomainModel(): Task {
        return Task(
            id = id,
            title = title,
            description = description,
            isCompleted = isCompleted,
            priority = try {
                Priority.valueOf(priority)
            } catch (e: IllegalArgumentException) {
                Priority.MEDIUM
            },
            dueDate = dueDate,
            createdAt = createdAt
        )
    }

    /**
     * Convierte un modelo de dominio a una entidad de Room.
     */
    private fun Task.toEntity(): TaskEntity {
        return TaskEntity(
            id = id,
            title = title,
            description = description,
            isCompleted = isCompleted,
            priority = priority.name,
            dueDate = dueDate,
            createdAt = createdAt
        )
    }
}
