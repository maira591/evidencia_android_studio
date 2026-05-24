package com.taskmanager

import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskPriority
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.data.db.entity.TaskType
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para la entidad Task.
 */
class TaskEntityTest {

    @Test
    fun `task default values are set correctly`() {
        val task = Task(title = "Test Task")

        assertEquals("Test Task", task.title)
        assertEquals("", task.description)
        assertEquals(TaskType.OTHER, task.type)
        assertEquals(TaskPriority.MEDIUM, task.priority)
        assertEquals(TaskStatus.PENDING, task.status)
        assertEquals(0L, task.dueDate)
        assertTrue(task.createdAt > 0)
    }

    @Test
    fun `task with all fields works correctly`() {
        val now = System.currentTimeMillis()
        val task = Task(
            id = 1,
            title = "Comprar víveres",
            description = "Leche, pan, huevos",
            type = TaskType.PERSONAL,
            priority = TaskPriority.HIGH,
            status = TaskStatus.IN_PROGRESS,
            dueDate = now + 86400000,
            createdAt = now
        )

        assertEquals(1L, task.id)
        assertEquals("Comprar víveres", task.title)
        assertEquals("Leche, pan, huevos", task.description)
        assertEquals(TaskType.PERSONAL, task.type)
        assertEquals(TaskPriority.HIGH, task.priority)
        assertEquals(TaskStatus.IN_PROGRESS, task.status)
        assertTrue(task.dueDate > now)
        assertEquals(now, task.createdAt)
    }

    @Test
    fun `task copy creates modified instance`() {
        val original = Task(title = "Original")
        val modified = original.copy(title = "Modificado")

        assertEquals("Original", original.title)
        assertEquals("Modificado", modified.title)
        assertEquals(original.id, modified.id)
        assertEquals(original.createdAt, modified.createdAt)
    }

    @Test
    fun `TaskType contains all expected types`() {
        assertTrue(TaskType.all.contains(TaskType.PERSONAL))
        assertTrue(TaskType.all.contains(TaskType.WORK))
        assertTrue(TaskType.all.contains(TaskType.STUDY))
        assertTrue(TaskType.all.contains(TaskType.HEALTH))
        assertTrue(TaskType.all.contains(TaskType.OTHER))
        assertEquals(5, TaskType.all.size)
    }

    @Test
    fun `TaskPriority contains all expected priorities`() {
        assertTrue(TaskPriority.all.contains(TaskPriority.HIGH))
        assertTrue(TaskPriority.all.contains(TaskPriority.MEDIUM))
        assertTrue(TaskPriority.all.contains(TaskPriority.LOW))
        assertEquals(3, TaskPriority.all.size)
    }
}
