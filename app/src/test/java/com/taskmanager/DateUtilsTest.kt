package com.taskmanager

import com.taskmanager.util.DateUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para DateUtils.
 */
class DateUtilsTest {

    @Test
    fun `formatDate returns formatted string for valid timestamp`() {
        val timestamp = 1700000000000L // Nov 2023
        val result = DateUtils.formatDate(timestamp)
        assertNotNull(result)
        assertTrue(result.contains("/"))
    }

    @Test
    fun `formatDate returns Sin fecha for zero timestamp`() {
        assertEquals("Sin fecha", DateUtils.formatDate(0L))
    }

    @Test
    fun `formatDate returns Sin fecha for negative timestamp`() {
        assertEquals("Sin fecha", DateUtils.formatDate(-1L))
    }

    @Test
    fun `formatDateTime returns formatted string with time`() {
        val timestamp = 1700000000000L
        val result = DateUtils.formatDateTime(timestamp)
        assertNotNull(result)
        assertTrue(result.contains(":"))
    }

    @Test
    fun `formatDateTime returns Sin fecha for zero timestamp`() {
        assertEquals("Sin fecha", DateUtils.formatDateTime(0L))
    }

    @Test
    fun `isOverdue returns true when dueDate is in past and not completed`() {
        val pastTimestamp = System.currentTimeMillis() - 86400000L // yesterday
        assertTrue(DateUtils.isOverdue(pastTimestamp, false))
    }

    @Test
    fun `isOverdue returns false when task is completed`() {
        val pastTimestamp = System.currentTimeMillis() - 86400000L // yesterday
        assertFalse(DateUtils.isOverdue(pastTimestamp, true))
    }

    @Test
    fun `isOverdue returns false when dueDate is zero`() {
        assertFalse(DateUtils.isOverdue(0L, false))
    }

    @Test
    fun `isOverdue returns false when dueDate is in future`() {
        val futureTimestamp = System.currentTimeMillis() + 86400000L // tomorrow
        assertFalse(DateUtils.isOverdue(futureTimestamp, false))
    }
}
