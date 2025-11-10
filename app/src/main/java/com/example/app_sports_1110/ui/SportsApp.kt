package com.example.app_sports_1110.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.data.UserPreferences
import com.example.app_sports_1110.ui.navigation.Screen
import com.example.app_sports_1110.ui.screens.LoginScreen
import com.example.app_sports_1110.ui.screens.MainScreen
import com.example.app_sports_1110.ui.screens.RegisterScreen
import com.example.app_sports_1110.ui.screens.WorkoutDetailScreen
import com.example.app_sports_1110.ui.screens.StatisticsScreen
import com.example.app_sports_1110.ui.screens.GoalsScreen
import com.example.app_sports_1110.ui.screens.PlansScreen
import com.example.app_sports_1110.ui.screens.TimerScreen
import com.example.app_sports_1110.ui.screens.CountdownScreen
import com.example.app_sports_1110.ui.screens.DistanceTimerScreen
import com.example.app_sports_1110.viewmodel.AuthViewModel

@Composable
fun SportsApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // 初始化数据访问
    val userPreferences = remember { UserPreferences(context) }
    val databaseProvider = remember { DatabaseProvider }
    
    // 创建ViewModel
    val authViewModel: AuthViewModel = viewModel {
        AuthViewModel(context, userPreferences, databaseProvider)
    }
    
    // 监听认证状态
    val authState by authViewModel.authState.collectAsState()
    val isLoggedIn by userPreferences.isLoggedIn.collectAsState(initial = false)
    val username by userPreferences.username.collectAsState(initial = "")
    
    // 处理导航
    LaunchedEffect(authState) {
        when (val state = authState) {
            is com.example.app_sports_1110.viewmodel.AuthState.Success -> {
                navController.navigate(Screen.Main.createRoute(state.username)) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
            else -> {}
        }
    }
    
    // 检查登录状态
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn && !username.isNullOrBlank()) {
            navController.navigate(Screen.Main.createRoute(username!!)) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                onLoginSuccess = { userId, username ->
                    // 登录逻辑在LoginScreen中处理
                }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }
        
        composable(Screen.Main.route) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username") ?: ""
            MainScreen(
                navController = navController,
                username = username,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.WorkoutDetail.route) { backStackEntry ->
            val workoutId = backStackEntry.arguments?.getString("workoutId")?.toIntOrNull()
            if (workoutId != null) {
                WorkoutDetailScreen(
                    navController = navController,
                    workoutId = workoutId,
                    onDeleteSuccess = { navController.popBackStack() }
                )
            }
        }
        composable(Screen.Statistics.route) {
            StatisticsScreen(navController = navController)
        }
        
        composable(Screen.Goals.route) {
            GoalsScreen(navController = navController)
        }
        
        composable(Screen.Plans.route) {
            PlansScreen(navController = navController)
        }
        
        composable(Screen.Timer.route) {
            TimerScreen(navController = navController)
        }
        
        composable(Screen.Countdown.route) {
            CountdownScreen(navController = navController)
        }
        
        composable(Screen.DistanceTimer.route) {
            DistanceTimerScreen(navController = navController)
        }
    }
}