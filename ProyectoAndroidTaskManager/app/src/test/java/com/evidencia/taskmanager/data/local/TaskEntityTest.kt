package com.evidencia.taskmanager.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para la entidad TaskEntity de Room.
 * Verifica la correcta creación y valores por defecto de la entidad.
 */
class TaskEntityTest {

    @Test
    fun `task entity should be created with default values`() {
        val entity = TaskEntity(
            title = "Test Entity"
        )

        assertEquals("Test Entity", entity.title)
        assertEquals("", entity.description)
        assertFalse(entity.isCompleted)
        assertEquals("MEDIUM", entity.priority)
        assertEquals(null, entity.dueDate)
        assertTrue(entity.id == 0L)
        assertTrue(entity.createdAt > 0)
    }

    @Test
    fun `task entity with all fields should be created correctly`() {
        val now = System.currentTimeMillis()
        val dueDate = now + 86400000L

        val entity = TaskEntity(
            id = 5L,
            title = "Entity completa",
            description = "Descripción detallada",
            isCompleted = true,
            priority = "HIGH",
            dueDate = dueDate,
            createdAt = now
        )

        assertEquals(5L, entity.id)
        assertEquals("Entity completa", entity.title)
        assertEquals("Descripción detallada", entity.description)
        assertTrue(entity.isCompleted)
        assertEquals("HIGH", entity.priority)
        assertEquals(dueDate, entity.dueDate)
        assertEquals(now, entity.createdAt)
    }

    @Test
    fun `task entity with low priority`() {
        val entity = TaskEntity(
            title = "Tarea baja",
            priority = "LOW"
        )

        assertEquals("LOW", entity.priority)
        assertFalse(entity.isCompleted)
    }

    @Test
    fun `task entity should have non-null default description`() {
        val entity = TaskEntity(title = "Test")
        assertNotNull(entity.description)
        assertEquals("", entity.description)
    }

    @Test
    fun `task entity auto-generated id should start at 0`() {
        val entity = TaskEntity(title = "Auto ID")
        assertEquals(0L, entity.id)
    }
}
