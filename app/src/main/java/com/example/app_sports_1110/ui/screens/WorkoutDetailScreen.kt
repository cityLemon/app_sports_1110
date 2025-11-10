package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.data.UserPreferences
import com.example.app_sports_1110.model.WorkoutRecord
import com.example.app_sports_1110.viewmodel.WorkoutViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    navController: NavController,
    workoutId: Int,
    onDeleteSuccess: () -> Unit,
    workoutViewModel: WorkoutViewModel? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context) }
    val databaseProvider = remember { DatabaseProvider }
    
    val viewModel = workoutViewModel ?: viewModel {
        WorkoutViewModel(context, databaseProvider)
    }
    
    val workoutState by viewModel.workoutState.collectAsState()
    val workouts by viewModel.workouts.collectAsState()
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    
    // 获取指定ID的运动记录
    val workout = workouts.find { it.id == workoutId }
    
    LaunchedEffect(workoutId) {
        userPreferences.userId.collect { userId ->
            userId?.let {
                viewModel.loadWorkouts(it)
            }
        }
    }
    
    when (workoutState) {
        is com.example.app_sports_1110.viewmodel.WorkoutState.Idle -> {
            // 空闲状态，不显示任何内容
        }
        is com.example.app_sports_1110.viewmodel.WorkoutState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is com.example.app_sports_1110.viewmodel.WorkoutState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "加载失败，请重试",
                    style = MaterialTheme.typography.bodyLarge,
                    color = androidx.compose.ui.graphics.Color.Red
                )
            }
        }
        is com.example.app_sports_1110.viewmodel.WorkoutState.Success -> {
            if (workout != null) {
                val formattedDate = workout.date?.let { dateFormat.format(it) } ?: "未知时间"
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("运动详情") },
                            navigationIcon = {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                                }
                            },
                            actions = {
                                IconButton(onClick = { showDeleteDialog = true }) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除")
                                }
                            }
                        )
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = workout.workoutType,
                                    style = MaterialTheme.typography.headlineLarge,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = androidx.compose.ui.graphics.Color.Gray
                                )
                            }
                        }
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                DetailRow("运动时长", "${workout.duration} 分钟")
                                if (workout.distance > 0) {
                                    DetailRow("运动距离", "${workout.distance} 公里")
                                }
                                if (workout.calories > 0) {
                                    DetailRow("消耗卡路里", "${workout.calories} 卡")
                                }
                            }
                        }
                        
                        if (workout.notes.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "备注",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = workout.notes,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "未找到运动记录",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这条运动记录吗？此操作无法撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            workout?.let {
                                viewModel.deleteWorkout(it)
                                showDeleteDialog = false
                                onDeleteSuccess()
                            }
                        }
                    }
                ) {
                    Text("删除", color = androidx.compose.ui.graphics.Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = androidx.compose.ui.graphics.Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}