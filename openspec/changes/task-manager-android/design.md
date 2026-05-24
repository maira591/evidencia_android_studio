# Design: Task Manager Android

## Architecture

```
MVVM + Repository Pattern
┌─────────────────────────────────────────────────┐
│  UI Layer (Views + Activities + Fragments)      │
│  ┌───────────────┐  ┌─────────────────────────┐ │
│  │ MainActivity   │  │ TaskListFragment        │ │
│  │ (SingleActivity)│  │ TaskDetailFragment      │ │
│  └───────┬───────┘  │ TaskFormFragment         │ │
│          │          └──────────┬──────────────┘ │
│     Navigation                   │               │
│     Component                    │ ViewModel     │
│                                  ▼               │
│  ┌─────────────────────────────────────────────┐ │
│  │ TaskViewModel                               │ │
│  │ - State: StateFlow<TaskUiState>             │ │
│  │ - Actions: create, update, delete, filter   │ │
│  └──────────────────┬──────────────────────────┘ │
├─────────────────────┼───────────────────────────┤
│  Data Layer         │                            │
│  ┌──────────────────▼──────────────────────────┐ │
│  │ TaskRepository                              │ │
│  │ - getTasks(): Flow<List<Task>>              │ │
│  │ - getTask(id): Flow<Task>                   │ │
│  │ - insert(task): Long                        │ │
│  │ - update(task)                              │ │
│  │ - delete(task)                              │ │
│  └──────────────────┬──────────────────────────┘ │
│  ┌──────────────────▼──────────────────────────┐ │
│  │ TaskDao (Room)                              │ │
│  │ - @Query, @Insert, @Update, @Delete         │ │
│  └──────────────────┬──────────────────────────┘ │
│  ┌──────────────────▼──────────────────────────┐ │
│  │ AppDatabase (Room) + SQLite                 │ │
│  │ - task_table                                │ │
│  │ - Callback: populateWithMockData()          │ │
│  └─────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────┘
```

## Package Structure

```
com.taskmanager/
├── TaskManagerApp.kt          # Application class
├── MainActivity.kt            # Single Activity
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt     # Room database + mock data callback
│   │   ├── TaskDao.kt         # DAO interface
│   │   └── entity/
│   │       └── Task.kt        # Entity data class
│   └── repository/
│       └── TaskRepository.kt  # Repository pattern
├── ui/
│   ├── navigation/
│   │   └── NavRoutes.kt       # Navigation route constants
│   ├── theme/
│   │   ├── Color.kt           # Material 3 colors
│   │   ├── Theme.kt           # Light/Dark themes
│   │   └── Type.kt            # Typography
│   ├── tasklist/
│   │   ├── TaskListFragment.kt
│   │   ├── TaskListAdapter.kt # RecyclerView adapter
│   │   └── TaskListViewModel.kt
│   ├── taskdetail/
│   │   ├── TaskDetailFragment.kt
│   │   └── TaskDetailViewModel.kt
│   └── taskform/
│       ├── TaskFormFragment.kt
│       └── TaskFormViewModel.kt
└── util/
    └── DateUtils.kt           # Date formatting helpers
```

## Navigation Graph

```
NavGraph:
├── taskList  (start)  → TaskListFragment
├── taskDetail/{id}    → TaskDetailFragment
└── taskForm?taskId    → TaskFormFragment (null = create, non-null = edit)
```

## Data Flow

```
User Action → Fragment → ViewModel (action call)
                         → Repository → Room DAO → SQLite
                         → StateFlow emit
Fragment observes StateFlow → UI update (RecyclerView)
```

## Mock Data Strategy

En `AppDatabase` callback `onCreate`:
- Verificar si la DB está vacía
- Si vacía, insertar 5-7 tareas mock con variedad de tipos, prioridades, estados y fechas

## Component Decisions

| Component | Decision | Rationale |
|-----------|----------|-----------|
| Database | Room (SQLite) | ORM estándar Android, type-safe queries |
| Async | Coroutines + Flow | Nativo Kotlin, cancellable scopes |
| Navigation | Navigation Component | Type-safe nav, Deep Link support |
| DI | Manual (singleton pattern) | Proyecto pequeño, evitar overhead de Hilt/Dagger |
| RecyclerView | ListAdapter + DiffUtil | Actualizaciones eficientes con animations |
| UI | Material Design 3 + XML layouts | Estabilidad y preview visual en Android Studio |
