package com.evidencia.taskmanager.domain

import com.evidencia.taskmanager.domain.model.Priority
import com.evidencia.taskmanager.domain.model.Task
import com.evidencia.taskmanager.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para el repositorio de tareas.
 * Utiliza una implementación falsa (fake) para evitar dependencia con Room.
 */
class TaskRepositoryTest {

    private lateinit var fakeRepository: FakeTaskRepository

    @Before
    fun setUp() {
        fakeRepository = FakeTaskRepository()
    }

    @Test
    fun `repository should start empty`() = runTest {
        val taskList = fakeRepository.getAllTasks().first()

        assertTrue(taskList.isEmpty())
    }

    @Test
    fun `repository should save and return task`() = runTest {
        val task = Task(title = "Tarea de prueba")
        val savedId = fakeRepository.saveTask(task)
        val savedTask = fakeRepository.getTaskById(savedId)

        assertNotNull(savedTask)
        assertEquals("Tarea de prueba", savedTask?.title)
        assertTrue(savedTask?.id ?: 0 > 0)
    }

    @Test
    fun `repository should return saved tasks in flow`() = runTest {
        val task1 = Task(title = "Tarea 1")
        val task2 = Task(title = "Tarea 2")

        fakeRepository.saveTask(task1)
        fakeRepository.saveTask(task2)

        val tasks = fakeRepository.getAllTasks().first()

        assertEquals(2, tasks.size)
        assertTrue(tasks.any { it.title == "Tarea 1" })
        assertTrue(tasks.any { it.title == "Tarea 2" })
    }

    @Test
    fun `repository should update task`() = runTest {
        val task = Task(title = "Original")
        val id = fakeRepository.saveTask(task)

        val updatedTask = task.copy(id = id, title = "Actualizada", isCompleted = true)
        fakeRepository.updateTask(updatedTask)

        val retrieved = fakeRepository.getTaskById(id)
        assertEquals("Actualizada", retrieved?.title)
        assertTrue(retrieved?.isCompleted == true)
    }

    @Test
    fun `repository should delete task`() = runTest {
        val task = Task(title = "A eliminar")
        val id = fakeRepository.saveTask(task)

        fakeRepository.deleteTaskById(id)

        val deleted = fakeRepository.getTaskById(id)
        assertEquals(null, deleted)
    }

    @Test
    fun `repository should filter by status`() = runTest {
        fakeRepository.saveTask(Task(title = "Pendiente 1"))
        fakeRepository.saveTask(Task(title = "Pendiente 2"))
        val completedId = fakeRepository.saveTask(Task(title = "Completada"))
        fakeRepository.updateTask(Task(id = completedId, title = "Completada", isCompleted = true))

        val pendingTasks = mutableListOf<Task>()
        fakeRepository.getTasksByStatus(false).collect { pendingTasks.addAll(it) }

        val completedTasks = mutableListOf<Task>()
        fakeRepository.getTasksByStatus(true).collect { completedTasks.addAll(it) }

        assertEquals(2, pendingTasks.size)
        assertEquals(1, completedTasks.size)
    }

    @Test
    fun `repository should filter by priority`() = runTest {
        fakeRepository.saveTask(Task(title = "Alta", priority = Priority.HIGH))
        fakeRepository.saveTask(Task(title = "Media", priority = Priority.MEDIUM))
        fakeRepository.saveTask(Task(title = "Baja", priority = Priority.LOW))

        val highTasks = mutableListOf<Task>()
        fakeRepository.getTasksByPriority(Priority.HIGH).collect { highTasks.addAll(it) }

        assertEquals(1, highTasks.size)
        assertEquals("Alta", highTasks.first().title)
    }

    @Test
    fun `repository should search tasks`() = runTest {
        fakeRepository.saveTask(Task(title = "Comprar leche", description = "Ir al supermercado"))
        fakeRepository.saveTask(Task(title = "Estudiar Kotlin", description = "Repasar conceptos"))
        fakeRepository.saveTask(Task(title = "Pagar facturas", description = "Servicios del mes"))

        val searchResults = mutableListOf<Task>()
        fakeRepository.searchTasks("leche").collect { searchResults.addAll(it) }

        assertEquals(1, searchResults.size)
        assertEquals("Comprar leche", searchResults.first().title)
    }

    @Test
    fun `repository counts should be correct`() = runTest {
        assertEquals(0, fakeRepository.getTaskCount())
        assertEquals(0, fakeRepository.getPendingTaskCount())
        assertEquals(0, fakeRepository.getCompletedTaskCount())

        fakeRepository.saveTask(Task(title = "Tarea 1"))
        fakeRepository.saveTask(Task(title = "Tarea 2"))
        val id3 = fakeRepository.saveTask(Task(title = "Tarea 3"))
        fakeRepository.updateTask(Task(id = id3, title = "Tarea 3", isCompleted = true))

        assertEquals(3, fakeRepository.getTaskCount())
        assertEquals(2, fakeRepository.getPendingTaskCount())
        assertEquals(1, fakeRepository.getCompletedTaskCount())
    }

    @Test
    fun `repository should delete all tasks`() = runTest {
        fakeRepository.saveTask(Task(title = "T 1"))
        fakeRepository.saveTask(Task(title = "T 2"))
        fakeRepository.saveTask(Task(title = "T 3"))

        assertEquals(3, fakeRepository.getTaskCount())

        fakeRepository.deleteAllTasks()

        assertEquals(0, fakeRepository.getTaskCount())
    }
}

/**
 * Implementación falsa del TaskRepository para pruebas unitarias.
 * Almacena tareas en memoria en lugar de usar Room/SQLite.
 */
class FakeTaskRepository : TaskRepository {

    private val tasks = mutableListOf<Task>()
    private val _tasksFlow = MutableStateFlow<List<Task>>(emptyList())
    private var nextId = 1L

    private fun refreshFlow() {
        _tasksFlow.value = tasks.toList()
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return _tasksFlow
    }

    override fun getTasksByStatus(isCompleted: Boolean): Flow<List<Task>> {
        return flowOf(tasks.filter { it.isCompleted == isCompleted })
    }

    override fun getTasksByPriority(priority: Priority): Flow<List<Task>> {
        return flowOf(tasks.filter { it.priority == priority })
    }

    override suspend fun getTaskById(id: Long): Task? {
        return tasks.find { it.id == id }
    }

    override fun searchTasks(query: String): Flow<List<Task>> {
        return flowOf(
            tasks.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        )
    }

    override suspend fun saveTask(task: Task): Long {
        val newTask = task.copy(id = nextId++)
        tasks.add(newTask)
        refreshFlow()
        return newTask.id
    }

    override suspend fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) {
            tasks[index] = task
            refreshFlow()
        }
    }

    override suspend fun deleteTask(task: Task) {
        tasks.removeAll { it.id == task.id }
        refreshFlow()
    }

    override suspend fun deleteTaskById(id: Long) {
        tasks.removeAll { it.id == id }
        refreshFlow()
    }

    override suspend fun deleteAllTasks() {
        tasks.clear()
        refreshFlow()
    }

    override suspend fun getTaskCount(): Int = tasks.size

    override suspend fun getPendingTaskCount(): Int = tasks.count { !it.isCompleted }

    override suspend fun getCompletedTaskCount(): Int = tasks.count { it.isCompleted }
}
