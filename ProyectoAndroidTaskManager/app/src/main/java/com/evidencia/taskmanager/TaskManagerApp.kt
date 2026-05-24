package com.evidencia.taskmanager

import android.app.Application
import com.evidencia.taskmanager.data.local.TaskDatabase
import com.evidencia.taskmanager.data.repository.TaskRepositoryImpl
import com.evidencia.taskmanager.domain.repository.TaskRepository

/**
 * Clase Application personalizada para Task Manager.
 * Inicializa dependencias globales como la base de datos y el repositorio.
 */
class TaskManagerApp : Application() {

    /**
     * Repositorio de tareas accesible desde toda la aplicación.
     * Se inicializa una única vez al crearse la aplicación.
     */
    lateinit var taskRepository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        initDependencies()
    }

    private fun initDependencies() {
        val database = TaskDatabase.getDatabase(this)
        taskRepository = TaskRepositoryImpl(database.taskDao())
    }
}
