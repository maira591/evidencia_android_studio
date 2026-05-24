package com.evidencia.taskmanager.domain.repository

import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz del repositorio de tareas (contrato).
 * Define las operaciones que el sistema puede realizar sobre las tareas.
 * Sigue el principio de inversión de dependencias (DIP) de Clean Architecture.
 */
interface TaskRepository {

    fun getAllTasks(): Flow<List<Task>>

    fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>>

    fun getTasksByPriority(priority: Priority): Flow<List<Task>>

    suspend fun getTaskById(id: Long): Task?

    fun searchTasks(query: String): Flow<List<Task>>

    suspend fun saveTask(task: Task): Long

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(task: Task)

    suspend fun deleteTaskById(id: Long)

    suspend fun deleteAllTasks()

    suspend fun getTaskCount(): Int

    suspend fun getPendingTaskCount(): Int

    suspend fun getCompletedTaskCount(): Int
}
