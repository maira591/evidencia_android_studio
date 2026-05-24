package com.taskmanager

import android.app.Application
import com.taskmanager.data.db.AppDatabase
import com.taskmanager.data.repository.TaskRepository

/**
 * Application class que inicializa los singletons del proyecto.
 * Como el proyecto es pequeño, evitamos Hilt/Dagger y usamos
 * inicialización manual (patrón singleton en AppDatabase).
 */
class TaskManagerApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var taskRepository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = AppDatabase.getDatabase(this)
        taskRepository = TaskRepository(database.taskDao())
    }

    companion object {
        lateinit var instance: TaskManagerApp
            private set
    }
}
