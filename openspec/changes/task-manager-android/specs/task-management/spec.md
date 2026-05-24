# Spec: Task Management

## Overview

Módulo principal de gestión de tareas. Permite crear, leer, actualizar y eliminar tareas con tipo, prioridad, estado y persistencia en SQLite via Room.

## Data Model

### Task Entity (Room)

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | `Long` (PK, auto-generate) | Identificador único |
| `title` | `String` | Título de la tarea |
| `description` | `String` | Descripción detallada |
| `type` | `String` | Tipo: `Personal`, `Trabajo`, `Estudio`, `Salud`, `Otros` |
| `priority` | `String` | Prioridad: `Alta`, `Media`, `Baja` |
| `status` | `String` | Estado: `Pendiente`, `En Progreso`, `Completada` |
| `dueDate` | `Long` | Fecha límite en timestamp (ms) |
| `createdAt` | `Long` | Fecha de creación en timestamp (ms) |

## Requirements

### R1: Listar tareas
- **Dado** que el usuario abre la app
- **Cuando** la pantalla principal carga
- **Entonces** MUST mostrar la lista de todas las tareas ordenadas por fecha de creación descendente
- **Y** SHOULD mostrar el título, tipo, prioridad, estado y fecha límite de cada tarea
- **Y** MAY mostrar un indicador visual si la tarea está vencida

### R2: Crear tarea
- **Dado** que el usuario está en la pantalla de creación
- **Cuando** completa los campos y presiona "Guardar"
- **Entonces** MUST validar que el título no esté vacío
- **Y** MUST persistir la tarea en SQLite via Room
- **Y** MUST mostrar la tarea en la lista principal
- **Y** SHOULD mostrar un mensaje de confirmación (Snackbar)

### R3: Editar tarea
- **Dado** que el usuario selecciona una tarea existente
- **Cuando** modifica los campos y presiona "Actualizar"
- **Entonces** MUST persistir los cambios en SQLite
- **Y** MUST reflejar los cambios en la lista principal

### R4: Eliminar tarea
- **Dado** que el usuario está en detalle/edición de una tarea
- **Cuando** presiona "Eliminar"
- **Entonces** MUST mostrar un diálogo de confirmación
- **Y** si confirma, MUST eliminar la tarea de SQLite
- **Y** MUST remover la tarea de la lista principal

### R5: Cambiar estado
- **Dado** que el usuario ve la lista de tareas
- **Cuando** hace clic en el checkbox/toggle de estado
- **Entonces** MUST cambiar el estado secuencialmente: Pendiente → En Progreso → Completada
- **Y** SHOULD actualizar la UI sin recargar la lista completa

### R6: Filtrar tareas por estado
- **Dado** que el usuario está en la pantalla principal
- **Cuando** selecciona un filtro de estado
- **Entonces** MUST mostrar solo las tareas que coinciden con el filtro
- **Y** SHOULD incluir opciones: Todas, Pendiente, En Progreso, Completada

### R7: Filtrar tareas por tipo
- **Dado** que el usuario está en la pantalla principal
- **Cuando** selecciona un filtro de tipo
- **Entonces** MUST mostrar solo las tareas del tipo seleccionado
- **Y** SHOULD incluir opciones: Todas, Personal, Trabajo, Estudio, Salud, Otros

### R8: Datos mock
- **Dado** que la app se inicia por primera vez
- **Cuando** la base de datos está vacía
- **Entonces** MUST precargar al menos 5 tareas de ejemplo con datos variados (distintos tipos, prioridades y estados)
- **Y** SHOULD incluir tareas con fecha vencida para demostrar el indicador visual

## UI/UX Requirements

- Tema Material Design 3 con Dynamic Colors (Monet) cuando esté disponible
- Soporte de modo claro y oscuro
- Animaciones suaves en transiciones de lista (ItemAnimator)
- Snackbar para confirmaciones de operaciones
- Diálogo de confirmación para eliminación
- Botón FAB para crear nueva tarea
- Toolbar con título y opción de filtro

## Technical Constraints

- **Lenguaje:** Kotlin
- **Base de datos:** Room (SQLite)
- **Arquitectura:** MVVM + Repository
- **Async:** Coroutines + Flow
- **Navegación:** Navigation Component
- **API mínima:** Android 7.0 (API 24)
- **Target API:** Android 14 (API 34)
