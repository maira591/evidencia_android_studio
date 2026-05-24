package com.taskmanager

import com.taskmanager.data.db.entity.TaskStatus
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para la lógica de estado de tareas.
 */
class TaskStatusTest {

    @Test
    fun `next from PENDING returns IN_PROGRESS`() {
        assertEquals(TaskStatus.IN_PROGRESS, TaskStatus.next(TaskStatus.PENDING))
    }

    @Test
    fun `next from IN_PROGRESS returns COMPLETED`() {
        assertEquals(TaskStatus.COMPLETED, TaskStatus.next(TaskStatus.IN_PROGRESS))
    }

    @Test
    fun `next from COMPLETED returns PENDING`() {
        assertEquals(TaskStatus.PENDING, TaskStatus.next(TaskStatus.COMPLETED))
    }

    @Test
    fun `next from unknown returns PENDING`() {
        assertEquals(TaskStatus.PENDING, TaskStatus.next("Unknown"))
    }

    @Test
    fun `all statuses list contains exactly 3 values`() {
        assertEquals(3, TaskStatus.all.size)
        assertTrue(TaskStatus.all.contains(TaskStatus.PENDING))
        assertTrue(TaskStatus.all.contains(TaskStatus.IN_PROGRESS))
        assertTrue(TaskStatus.all.contains(TaskStatus.COMPLETED))
    }
}
