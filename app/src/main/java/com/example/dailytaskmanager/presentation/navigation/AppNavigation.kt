// app/src/main/java/com/example/dailytaskmanager/presentation/navigation/AppNavigation.kt
package com.example.dailytaskmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dailytaskmanager.presentation.task_form.TaskFormScreen
import com.example.dailytaskmanager.presentation.task_list.TaskListScreen

object AppRoute {
    const val TASK_LIST = "task_list"
    const val TASK_CREATE = "task_create"
    const val TASK_DETAIL = "task_detail/{taskId}"

    fun taskDetail(taskId: Long): String {
        return "task_detail/$taskId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.TASK_LIST
    ) {
        composable(AppRoute.TASK_LIST) {
            TaskListScreen(
                onCreateTask = {
                    navController.navigate(AppRoute.TASK_CREATE)
                },
                onOpenTask = { taskId ->
                    navController.navigate(AppRoute.taskDetail(taskId))
                }
            )
        }

        composable(AppRoute.TASK_CREATE) {
            TaskFormScreen(
                taskId = null,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.TASK_DETAIL,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId")

            TaskFormScreen(
                taskId = taskId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}