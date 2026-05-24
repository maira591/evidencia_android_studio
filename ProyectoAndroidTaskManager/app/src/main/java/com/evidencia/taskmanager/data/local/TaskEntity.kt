package com.evidencia.taskmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Room para la tabla de tareas.
 * Representa una tarea persistida en la base de datos local SQLite.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val dueDate: Long? = null,       // timestamp en milisegundos
    val createdAt: Long = System.currentTimeMillis()
)
