package com.taskmanager

import com.taskmanager.data.db.TaskDao
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskPriority
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.data.db.entity.TaskType
import com.taskmanager.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para TaskRepository usando un DAO mock.
 */
class TaskRepositoryTest {

    private lateinit var repository: TaskRepository
    private lateinit var mockDao: MockTaskDao

    @Before
    fun setup() {
        mockDao = MockTaskDao()
        repository = TaskRepository(mockDao)
    }

    @Test
    fun `get all tasks returns flow of tasks`() = runBlocking {
        val tasks = repository.allTasks.first()
        assertEquals(3, tasks.size)
    }

    @Test
    fun `get tasks by status returns filtered tasks`() = runBlocking {
        val pendingTasks = repository.getTasksByStatus(TaskStatus.PENDING).first()
        assertEquals(2, pendingTasks.size)
        assertTrue(pendingTasks.all { it.status == TaskStatus.PENDING })
    }

    @Test
    fun `get tasks by type returns filtered tasks`() = runBlocking {
        val workTasks = repository.getTasksByType(TaskType.WORK).first()
        assertEquals(1, workTasks.size)
        assertTrue(workTasks.all { it.type == TaskType.WORK })
    }

    @Test
    fun `insert task adds to DAO`() = runBlocking {
        val task = Task(
            title = "Nueva tarea",
            type = TaskType.STUDY,
            priority = TaskPriority.HIGH,
            status = TaskStatus.PENDING
        )
        val id = repository.insertTask(task)
        assertTrue(id > 0)
        assertEquals(4, mockDao.tasks.size)
    }

    @Test
    fun `delete task removes from DAO`() = runBlocking {
        val task = mockDao.tasks[0]
        repository.deleteTask(task)
        assertEquals(2, mockDao.tasks.size)
    }

    @Test
    fun `update task modifies existing task`() = runBlocking {
        val task = mockDao.tasks[0].copy(title = "Título actualizado")
        repository.updateTask(task)
        val updated = mockDao.tasks.find { it.id == task.id }
        assertNotNull(updated)
        assertEquals("Título actualizado", updated?.title)
    }

    /**
     * Mock de TaskDao para pruebas sin base de datos real.
     */
    class MockTaskDao : TaskDao {
        val tasks = mutableListOf(
            Task(id = 1, title = "Tarea 1", type = TaskType.WORK, priority = TaskPriority.HIGH, status = TaskStatus.PENDING),
            Task(id = 2, title = "Tarea 2", type = TaskType.PERSONAL, priority = TaskPriority.MEDIUM, status = TaskStatus.PENDING),
            Task(id = 3, title = "Tarea 3", type = TaskType.STUDY, priority = TaskPriority.LOW, status = TaskStatus.COMPLETED)
        )
        private var nextId = 4L

        override fun getAllTasks() = MutableStateFlow(tasks.toList())

        override fun getTaskById(taskId: Long) =
            MutableStateFlow(tasks.find { it.id == taskId })

        override fun getTasksByStatus(status: String) =
            MutableStateFlow(tasks.filter { it.status == status })

        override fun getTasksByType(type: String) =
            MutableStateFlow(tasks.filter { it.type == type })

        override fun getTasksByStatusAndType(status: String, type: String) =
            MutableStateFlow(tasks.filter { it.status == status && it.type == type })

        override suspend fun insertTask(task: Task): Long {
            val newTask = task.copy(id = nextId++)
            tasks.add(newTask)
            return newTask.id
        }

        override suspend fun updateTask(task: Task) {
            val index = tasks.indexOfFirst { it.id == task.id }
            if (index >= 0) tasks[index] = task
        }

        override suspend fun deleteTask(task: Task) {
            tasks.removeAll { it.id == task.id }
        }

        override suspend fun deleteTaskById(taskId: Long) {
            tasks.removeAll { it.id == taskId }
        }

        override suspend fun getTaskCount(): Int = tasks.size
    }
}
