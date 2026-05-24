package com.evidencia.taskmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.evidencia.taskmanager.TaskManagerApp
import com.evidencia.taskmanager.ui.screen.addtask.AddEditTaskScreen
import com.evidencia.taskmanager.ui.screen.addtask.AddEditTaskViewModel
import com.evidencia.taskmanager.ui.screen.home.HomeScreen
import com.evidencia.taskmanager.ui.screen.home.HomeViewModel

/**
 * Rutas de navegación de la aplicación.
 */
object Routes {
    const val HOME = "home"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task/{taskId}"

    fun editTask(taskId: Long) = "edit_task/$taskId"
}

/**
 * Grafo de navegación principal de la aplicación.
 * Define las transiciones entre pantallas.
 */
@Composable
fun TaskManagerNavGraph(
    navController: NavHostController,
    app: TaskManagerApp
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.taskRepository)
            )
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAddTask = {
                    navController.navigate(Routes.ADD_TASK)
                },
                onNavigateToEditTask = { taskId ->
                    navController.navigate(Routes.editTask(taskId))
                }
            )
        }

        composable(Routes.ADD_TASK) {
            val viewModel: AddEditTaskViewModel = viewModel(
                factory = AddEditTaskViewModel.Factory(app.taskRepository)
            )
            AddEditTaskScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_TASK,
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: return@composable
            val viewModel: AddEditTaskViewModel = viewModel(
                factory = AddEditTaskViewModel.Factory(app.taskRepository, taskId)
            )
            AddEditTaskScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
