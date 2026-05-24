package com.taskmanager.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskPriority
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.data.db.entity.TaskType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "task_manager_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateMockData(database.taskDao())
                }
            }
        }
    }
}

/**
 * Pobla la base de datos con datos de ejemplo (mock) cuando se crea por primera vez.
 * Incluye tareas variadas en tipo, prioridad, estado y fechas para demostrar
 * todas las funcionalidades de la app.
 */
suspend fun populateMockData(dao: com.taskmanager.data.db.TaskDao) {
    if (dao.getTaskCount() > 0) return

    val now = System.currentTimeMillis()
    val calendar = Calendar.getInstance()

    // Hoy
    val today = now

    // Ayer
    calendar.timeInMillis = now
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = calendar.timeInMillis

    // Mañana
    calendar.timeInMillis = now
    calendar.add(Calendar.DAY_OF_YEAR, 1)
    val tomorrow = calendar.timeInMillis

    // Semana que viene
    calendar.timeInMillis = now
    calendar.add(Calendar.DAY_OF_YEAR, 7)
    val nextWeek = calendar.timeInMillis

    // Semana pasada (vencida)
    calendar.timeInMillis = now
    calendar.add(Calendar.DAY_OF_YEAR, -7)
    val lastWeek = calendar.timeInMillis

    val mockTasks = listOf(
        Task(
            title = "Preparar presentación del proyecto",
            description = "Crear slides para la presentación final del módulo de programación móvil. Incluir diagramas de arquitectura y capturas de pantalla.",
            type = TaskType.WORK,
            priority = TaskPriority.HIGH,
            status = TaskStatus.IN_PROGRESS,
            dueDate = tomorrow,
            createdAt = yesterday
        ),
        Task(
            title = "Estudiar Android Jetpack Compose",
            description = "Completar el tutorial de Jetpack Compose en el developer.android.com y hacer el ejemplo de práctica.",
            type = TaskType.STUDY,
            priority = TaskPriority.HIGH,
            status = TaskStatus.PENDING,
            dueDate = nextWeek,
            createdAt = yesterday
        ),
        Task(
            title = "Ir al gimnasio",
            description = "Rutina de pecho y tríceps. No olvidar la botella de agua y la toalla.",
            type = TaskType.HEALTH,
            priority = TaskPriority.MEDIUM,
            status = TaskStatus.PENDING,
            dueDate = today,
            createdAt = lastWeek
        ),
        Task(
            title = "Pagar factura de internet",
            description = "Vence el plazo sin recargo. Pagar antes de las 6 PM.",
            type = TaskType.PERSONAL,
            priority = TaskPriority.HIGH,
            status = TaskStatus.COMPLETED,
            dueDate = yesterday,
            createdAt = lastWeek
        ),
        Task(
            title = "Comprar regalo de cumpleaños",
            description = "Cumpleaños de mamá. Comprar algo especial, tengo presupuesto de $200.",
            type = TaskType.PERSONAL,
            priority = TaskPriority.MEDIUM,
            status = TaskStatus.PENDING,
            dueDate = tomorrow,
            createdAt = lastWeek
        ),
        Task(
            title = "Revisión de código del equipo",
            description = "Revisar el PR #42 del repositorio del proyecto. Dejar comentarios constructivos.",
            type = TaskType.WORK,
            priority = TaskPriority.LOW,
            status = TaskStatus.COMPLETED,
            dueDate = yesterday,
            createdAt = lastWeek
        ),
        Task(
            title = "Leer capítulo 5 del libro de arquitectura",
            description = "Capítulo sobre Clean Architecture y cómo aplicarlo en Android. Hacer resumen ejecutivo.",
            type = TaskType.STUDY,
            priority = TaskPriority.LOW,
            status = TaskStatus.PENDING,
            dueDate = nextWeek,
            createdAt = lastWeek
        ),
        Task(
            title = "Tarea vencida importante",
            description = "Esta tarea debió completarse la semana pasada. Muestra el indicador visual de vencimiento.",
            type = TaskType.OTHER,
            priority = TaskPriority.HIGH,
            status = TaskStatus.PENDING,
            dueDate = lastWeek,
            createdAt = lastWeek
        )
    )

    mockTasks.forEach { task ->
        dao.insertTask(task)
    }
}
