package com.taskmanager.ui.navigation

/**
 * Constantes de rutas de navegación.
 */
object NavRoutes {
    const val TASK_LIST = "taskList"
    const val TASK_DETAIL = "taskDetail/{taskId}"
    const val TASK_FORM = "taskForm?taskId={taskId}"

    fun taskDetail(taskId: Long) = "taskDetail/$taskId"
    fun taskForm(taskId: Long? = null) =
        if (taskId != null) "taskForm?taskId=$taskId" else "taskForm"
}
