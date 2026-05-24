# Tasks: Task Manager Android

## Review Workload Forecast

- **Estimated changed lines**: ~1500 (new project)
- **400-line budget risk**: High
- **Chained PRs recommended**: Yes (split into 2-3 batches)
- **Decision needed before apply**: Yes

## T1 — Project Scaffold + Database Layer

**Files**: `build.gradle.kts`, `AndroidManifest.xml`, `AppDatabase.kt`, `TaskDao.kt`, `Task.kt`, `TaskRepository.kt`

| # | Task | Description |
|---|------|-------------|
| 1.1 | Create Android project structure | Configurar Gradle (Kotlin DSL), AGP, dependencias Room, Navigation, Material 3, Coroutines |
| 1.2 | Implement Task entity | Data class con anotaciones Room (id, title, description, type, priority, status, dueDate, createdAt) |
| 1.3 | Implement TaskDao | Interface Room con insert, update, delete, getAll, getById, filterByStatus, filterByType |
| 1.4 | Implement AppDatabase | Clase abstracta Room DB + callback `onCreate` para poblar datos mock |
| 1.5 | Implement TaskRepository | Wrapper de TaskDao con Flow para todas las queries |

**Verification**: `./gradlew :app:compileDebugKotlin` pasa sin errores.

## T2 — Theme + Navigation + Activity

**Files**: `Color.kt`, `Theme.kt`, `Type.kt`, `NavRoutes.kt`, `MainActivity.kt`, `nav_graph.xml`

| # | Task | Description |
|---|------|-------------|
| 2.1 | Implement Material 3 theme | Colores, tema claro/oscuro, tipografía |
| 2.2 | Implement Navigation graph | Routes para taskList, taskDetail/{id}, taskForm?taskId |
| 2.3 | Implement MainActivity | Single Activity con NavHostFragment y setup de tema |

**Verification**: App navega entre pantallas vacías sin crash.

## T3 — Task List Screen

**Files**: `TaskListFragment.kt`, `TaskListViewModel.kt`, `TaskListAdapter.kt`, `fragment_task_list.xml`, `item_task.xml`

| # | Task | Description |
|---|------|-------------|
| 3.1 | Create TaskListViewModel | StateFlow con lista de tareas, filtros por estado/tipo, acciones CRUD |
| 3.2 | Create TaskListAdapter | ListAdapter con DiffUtil, chips de tipo y prioridad, checkbox de estado |
| 3.3 | Create TaskListFragment | RecyclerView + FAB + filter chips + SwipeRefresh |
| 3.4 | Create layout XMLs | Lista con cards Material 3, estados visuales, indicador de vencimiento |
| 3.5 | Wire ViewModel to Fragment | Observar StateFlow, manejar eventos de UI |

**Verification**: Lista muestra tareas mock con diseño Material 3.

## T4 — Task Detail Screen

**Files**: `TaskDetailFragment.kt`, `TaskDetailViewModel.kt`, `fragment_task_detail.xml`

| # | Task | Description |
|---|------|-------------|
| 4.1 | Create TaskDetailViewModel | Cargar tarea por ID, exponer estado con Flow |
| 4.2 | Create TaskDetailFragment | Mostrar todos los campos, botones Editar/Eliminar, confirmación de borrado |
| 4.3 | Create detail layout XML | Cards con secciones: info, descripción, fechas, acciones |

**Verification**: Detalle muestra toda la info de la tarea, eliminar funciona con confirmación.

## T5 — Task Form Screen (Create + Edit)

**Files**: `TaskFormFragment.kt`, `TaskFormViewModel.kt`, `fragment_task_form.xml`

| # | Task | Description |
|---|------|-------------|
| 5.1 | Create TaskFormViewModel | Lógica de validación, inserción/actualización vía Repository |
| 5.2 | Create TaskFormFragment | Formulario con campos: título, descripción, tipo (dropdown), prioridad (radio), fecha (DatePicker), estado |
| 5.3 | Create form layout XML | TextInputLayout, chips, DatePicker dialog |
| 5.4 | Handle edit mode | Cargar datos existentes si taskId está presente en nav args |

**Verification**: Crear y editar tareas persiste correctamente en SQLite.

## T6 — Filtering + Polish

**Files**: `TaskListViewModel.kt`, `TaskListFragment.kt`

| # | Task | Description |
|---|------|-------------|
| 6.1 | Implement filter by status | Chips de filtro en toolbar |
| 6.2 | Implement filter by type | Chips o dropdown de tipo |
| 6.3 | UI polish | Snackbar feedback, empty state, animations |

**Verification**: Filtros funcionan combinados, UI responde visualmente.
