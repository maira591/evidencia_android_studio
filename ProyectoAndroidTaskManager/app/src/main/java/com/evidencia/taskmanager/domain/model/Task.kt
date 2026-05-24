package com.evidencia.taskmanager.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Modelo de dominio para una tarea.
 * Representa una tarea en el núcleo de la aplicación, independiente de la persistencia.
 */
data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Retorna la fecha de vencimiento formateada para mostrar en UI.
     */
    val formattedDueDate: String
        get() {
            if (dueDate == null) return "Sin fecha"
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            return formatter.format(Date(dueDate))
        }

    /**
     * Retorna la fecha de creación formateada.
     */
    val formattedCreatedAt: String
        get() {
            val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            return formatter.format(Date(createdAt))
        }

    /**
     * Verifica si la tarea está vencida (no completada y fecha pasada).
     */
    val isOverdue: Boolean
        get() = !isCompleted && dueDate != null && dueDate < System.currentTimeMillis()
}
