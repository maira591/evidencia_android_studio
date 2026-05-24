# Proposal: Task Manager Android

## Intent

Crear una aplicación Android nativa para gestión de tareas (Task Manager) con SQLite (via Room), que permita a los usuarios organizar su trabajo diario mediante operaciones CRUD sobre tareas con tipo, prioridad, estado, y persistencia local con datos mock precargados.

## Scope

### In Scope
- Pantalla principal con lista de tareas
- Creación de tareas (título, descripción, tipo, fecha límite, prioridad)
- Edición y eliminación de tareas
- Marcado de tareas como completadas
- Filtrado por estado (Pendiente, En Progreso, Completada)
- Categorización por prioridad (Alta, Media, Baja)
- Categorización por tipo (Personal, Trabajo, Estudio, Salud, Otros)
- Persistencia local con Room sobre SQLite
- Datos mock precargados para desarrollo
- UI con Material Design 3 (visualmente pulida y funcional)
- Arquitectura MVVM con Jetpack Components

### Out of Scope
- Autenticación de usuarios / múltiples usuarios
- Sincronización en la nube
- Notificaciones push
- Widgets de pantalla de inicio
- Modo offline/online

## Capabilities

### New Capabilities
- `task-management`: CRUD completo de tareas con prioridad, estado, fecha límite y descripción

### Modified Capabilities
- None (greenfield project)

## Approach

Arquitectura MVVM con una sola Activity y Navigation Component. Room como capa de persistencia local. Repository pattern para desacoplar el acceso a datos. ViewModels exponiendo estado mediante StateFlow. Coroutines para operaciones asíncronas.

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `app/src/main/java/com/taskmanager/` | New | Código fuente completo de la app |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Curva de aprendizaje Room + Coroutines | Low | Documentación oficial y patrones estándar |
| Compatibilidad de versiones Android | Low | Apuntar a API 24+ (95% de cobertura) |

## Rollback Plan

Antes del primer commit no hay rollback posible. Durante desarrollo: git revert y build limpio.

## Dependencies

- Android Studio Hedgehog o superior
- Gradle 8.x con AGP 8.x
- Kotlin 1.9.x
- JDK 17

## Success Criteria

- [ ] App compila sin errores con `./gradlew assembleDebug`
- [ ] APK generada se instala en emulador/dispositivo
- [ ] CRUD de tareas funciona end-to-end
- [ ] Pruebas unitarias pasan para ViewModels y Repository
