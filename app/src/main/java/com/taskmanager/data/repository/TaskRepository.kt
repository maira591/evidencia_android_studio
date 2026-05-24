package com.taskmanager.data.repository

import com.taskmanager.data.db.TaskDao
import com.taskmanager.data.db.entity.Task
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que abstrae el acceso a datos de tareas.
 * Provee una API limpia para que los ViewModels consuman datos
 * sin conocer la implementación de persistencia (Room/SQLite).
 */
class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    fun getTaskById(taskId: Long): Flow<Task?> = taskDao.getTaskById(taskId)

    fun getTasksByStatus(status: String): Flow<List<Task>> = taskDao.getTasksByStatus(status)

    fun getTasksByType(type: String): Flow<List<Task>> = taskDao.getTasksByType(type)

    fun getTasksByStatusAndType(status: String, type: String): Flow<List<Task>> =
        taskDao.getTasksByStatusAndType(status, type)

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(taskId: Long) = taskDao.deleteTaskById(taskId)
}
