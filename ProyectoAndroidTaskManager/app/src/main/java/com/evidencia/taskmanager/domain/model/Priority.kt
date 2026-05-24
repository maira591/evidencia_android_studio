package com.evidencia.taskmanager.domain.model

/**
 * Niveles de prioridad para las tareas.
 * Define la importancia relativa de cada tarea.
 */
enum class Priority(val displayName: String, val value: Int) {
    HIGH("Alta", 3),
    MEDIUM("Media", 2),
    LOW("Baja", 1);

    companion object {
        fun fromDisplayName(name: String): Priority {
            return entries.find { it.displayName == name } ?: MEDIUM
        }
    }
}
