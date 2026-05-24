package com.taskmanager.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_table")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "type")
    val type: String = TaskType.OTHER,

    @ColumnInfo(name = "priority")
    val priority: String = TaskPriority.MEDIUM,

    @ColumnInfo(name = "status")
    val status: String = TaskStatus.PENDING,

    @ColumnInfo(name = "due_date")
    val dueDate: Long = 0L,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

object TaskType {
    const val PERSONAL = "Personal"
    const val WORK = "Trabajo"
    const val STUDY = "Estudio"
    const val HEALTH = "Salud"
    const val OTHER = "Otros"

    val all = listOf(PERSONAL, WORK, STUDY, HEALTH, OTHER)
}

object TaskPriority {
    const val HIGH = "Alta"
    const val MEDIUM = "Media"
    const val LOW = "Baja"

    val all = listOf(HIGH, MEDIUM, LOW)
}

object TaskStatus {
    const val PENDING = "Pendiente"
    const val IN_PROGRESS = "En Progreso"
    const val COMPLETED = "Completada"

    val all = listOf(PENDING, IN_PROGRESS, COMPLETED)

    fun next(current: String): String {
        return when (current) {
            PENDING -> IN_PROGRESS
            IN_PROGRESS -> COMPLETED
            COMPLETED -> PENDING
            else -> PENDING
        }
    }
}
