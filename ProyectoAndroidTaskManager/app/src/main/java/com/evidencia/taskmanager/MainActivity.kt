package com.evidencia.taskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.evidencia.taskmanager.ui.navigation.TaskManagerNavGraph
import com.evidencia.taskmanager.ui.theme.TaskManagerTheme

/**
 * Actividad principal de la aplicación Task Manager.
 * Configura el tema y el grafo /de navegación.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TaskManagerApp

        setContent {
            TaskManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    TaskManagerNavGraph(
                        navController = navController,
                        app = app
                    )
                }
            }
        }
    }
}
