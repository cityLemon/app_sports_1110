package com.example.app_sports_1110.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main/{username}") {
        fun createRoute(username: String) = "main/$username"
    }
    object WorkoutDetail : Screen("workout_detail/{workoutId}") {
        fun createRoute(workoutId: Int) = "workout_detail/$workoutId"
    }
    object Statistics : Screen("statistics")
    object Goals : Screen("goals")
    object Plans : Screen("plans")
    object Timer : Screen("timer")
    object Countdown : Screen("countdown")
    object DistanceTimer : Screen("distance_timer")
}