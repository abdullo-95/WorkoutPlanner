package com.example.workoutplanner.ui.navigation

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object RegisterStep1 : Screen("register_step1")
    data object RegisterStep2 : Screen("register_step2")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object WorkoutSelect : Screen("workout_select")
    data object CreateProgram : Screen("create_program")
    data object ProgramsList : Screen("programs_list")
    data object ActiveWorkout : Screen("active_workout")
    data object Result : Screen("result")
    data object History : Screen("history")
    data object Detail : Screen("detail/{workoutId}") {
        fun createRoute(workoutId: String) = "detail/$workoutId"
    }
    data object Settings : Screen("settings")
}
