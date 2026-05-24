package com.evidencia.taskmanager.domain

import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para el modelo de dominio Task.
 * Verifica la correcta creación, formateo y estados de las tareas.
 */
class TaskTest {

    @Test
    fun `task should be created with default values`() {
        val task = Task(title = "Test Task")

        assertEquals("Test Task", task.title)
        assertEquals("", task.description)
        assertFalse(task.isCompleted)
        assertEquals(Priority.MEDIUM, task.priority)
        assertEquals(null, task.dueDate)
        assertTrue(task.id == 0L)
    }

    @Test
    fun `task with all fields should be created correctly`() {
        val now = System.currentTimeMillis()
        val dueDate = now + 86400000L // +1 día

        val task = Task(
            id = 1L,
            title = "Completar informe",
            description = "Terminar el informe mensual",
            isCompleted = false,
            priority = Priority.HIGH,
            dueDate = dueDate,
            createdAt = now
        )

        assertEquals(1L, task.id)
        assertEquals("Completar informe", task.title)
        assertEquals("Terminar el informe mensual", task.description)
        assertFalse(task.isCompleted)
        assertEquals(Priority.HIGH, task.priority)
        assertEquals(dueDate, task.dueDate)
        assertEquals(now, task.createdAt)
    }

    @Test
    fun `completed task should have isCompleted true`() {
        val task = Task(
            title = "Tarea completada",
            isCompleted = true
        )

        assertTrue(task.isCompleted)
    }

    @Test
    fun `task without due date should return Sin fecha`() {
        val task = Task(title = "Sin fecha")

        assertEquals("Sin fecha", task.formattedDueDate)
    }

    @Test
    fun `task with due date should return formatted date`() {
        // 25 de diciembre de 2024
        val calendar = java.util.Calendar.getInstance()
        calendar.set(2024, java.util.Calendar.DECEMBER, 25, 0, 0, 0)
        val dueDate = calendar.timeInMillis

        val task = Task(title = "Navidad", dueDate = dueDate)

        assertEquals("25/12/2024", task.formattedDueDate)
    }

    @Test
    fun `overdue task should be detected correctly`() {
        val yesterday = System.currentTimeMillis() - 86400000L // -1 día

        val task = Task(
            title = "Tarea vencida",
            dueDate = yesterday,
            isCompleted = false
        )

        assertTrue("Task should be overdue", task.isOverdue)
    }

    @Test
    fun `completed overdue task should not be marked as overdue`() {
        val yesterday = System.currentTimeMillis() - 86400000L

        val task = Task(
            title = "Tarea completada a tiempo",
            dueDate = yesterday,
            isCompleted = true
        )

        assertFalse("Completed task should not be overdue", task.isOverdue)
    }

    @Test
    fun `future task should not be overdue`() {
        val tomorrow = System.currentTimeMillis() + 86400000L

        val task = Task(
            title = "Tarea futura",
            dueDate = tomorrow,
            isCompleted = false
        )

        assertFalse("Future task should not be overdue", task.isOverdue)
    }

    @Test
    fun `priority display names should be correct`() {
        assertEquals("Alta", Priority.HIGH.displayName)
        assertEquals("Media", Priority.MEDIUM.displayName)
        assertEquals("Baja", Priority.LOW.displayName)
    }

    @Test
    fun `priority should have correct values`() {
        assertTrue(Priority.HIGH.value > Priority.MEDIUM.value)
        assertTrue(Priority.MEDIUM.value > Priority.LOW.value)
    }

    @Test
    fun `priority from display name should work`() {
        assertEquals(Priority.HIGH, Priority.fromDisplayName("Alta"))
        assertEquals(Priority.MEDIUM, Priority.fromDisplayName("Media"))
        assertEquals(Priority.LOW, Priority.fromDisplayName("Baja"))
        assertEquals(Priority.MEDIUM, Priority.fromDisplayName("Invalida"))
    }

    @Test
    fun `task copy should create new instance with modified fields`() {
        val task = Task(
            id = 1L,
            title = "Original",
            isCompleted = false
        )

        val completedTask = task.copy(isCompleted = true)

        assertEquals(1L, completedTask.id)
        assertEquals("Original", completedTask.title)
        assertTrue(completedTask.isCompleted)
        assertFalse(task.isCompleted) // Original no se modifica (inmutabilidad)
    }
}
