package com.taskmanager.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Utilidades para formateo y manipulación de fechas.
 */
object DateUtils {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val dayMonthFormat = SimpleDateFormat("dd MMM", Locale("es"))

    /**
     * Formatea un timestamp a dd/MM/yyyy
     */
    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0L) return "Sin fecha"
        return dateFormat.format(Date(timestamp))
    }

    /**
     * Formatea un timestamp a dd/MM/yyyy HH:mm
     */
    fun formatDateTime(timestamp: Long): String {
        if (timestamp <= 0L) return "Sin fecha"
        return dateTimeFormat.format(Date(timestamp))
    }

    /**
     * Formatea un timestamp a formato amigable: "Hoy", "Ayer" o "dd MMM"
     */
    fun formatRelative(timestamp: Long): String {
        if (timestamp <= 0L) return "Sin fecha"

        val now = Calendar.getInstance()
        val taskDate = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(now, taskDate) -> "Hoy"
            isYesterday(now, taskDate) -> "Ayer"
            else -> dayMonthFormat.format(Date(timestamp))
        }
    }

    /**
     * Verifica si la fecha de vencimiento ya pasó y la tarea no está completada.
     */
    fun isOverdue(dueDate: Long, isCompleted: Boolean): Boolean {
        if (isCompleted || dueDate <= 0L) return false
        return dueDate < System.currentTimeMillis()
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, taskDate: Calendar): Boolean {
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(yesterday, taskDate)
    }
}
