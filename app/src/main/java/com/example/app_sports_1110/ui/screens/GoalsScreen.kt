package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.data.UserPreferences
import com.example.app_sports_1110.model.ExerciseGoal
import com.example.app_sports_1110.viewmodel.ExerciseGoalViewModel
import com.example.app_sports_1110.viewmodel.GoalState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    navController: NavController,
    goalViewModel: ExerciseGoalViewModel? = null
) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val databaseProvider = remember { DatabaseProvider }
    
    val viewModel = goalViewModel ?: viewModel {
        ExerciseGoalViewModel(context, databaseProvider)
    }
    
    val goalState by viewModel.goalState.collectAsState()
    val activeGoals by viewModel.activeGoals.collectAsState()
    val userId by userPreferences.userId.collectAsState(initial = null)
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<ExerciseGoal?>(null) }
    
    LaunchedEffect(userId) {
        userId?.let {
            viewModel.loadActiveGoals(it)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("运动目标") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "添加目标")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (goalState) {
            is GoalState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is GoalState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (goalState as GoalState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                if (activeGoals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无运动目标\n点击右上角添加新目标",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp)
                    ) {
                        items(activeGoals) { goal ->
                            GoalCard(
                                goal = goal,
                                onDeleteClick = { showDeleteDialog = goal }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
    
    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { goalType, duration, distance, calories ->
                userId?.let {
                    viewModel.addGoal(it, goalType, duration, distance, calories)
                }
                showAddDialog = false
            }
        )
    }
    
    showDeleteDialog?.let { goal ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除目标") },
            text = { Text("确定要删除这个目标吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deactivateGoal(goal.id, goal.userId)
                        showDeleteDialog = null
                    }
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun GoalCard(
    goal: ExerciseGoal,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (goal.goalType) {
                        "daily" -> "每日目标"
                        "weekly" -> "每周目标"
                        "monthly" -> "每月目标"
                        else -> goal.goalType
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GoalMetric("时长", "${goal.targetDuration}分钟")
                GoalMetric("距离", "${goal.targetDistance}公里")
                GoalMetric("卡路里", "${goal.targetCalories}")
            }
        }
    }
}

@Composable
fun GoalMetric(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Float, Int) -> Unit
) {
    var goalType by remember { mutableStateOf("weekly") }
    var duration by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    
    val goalTypes = listOf(
        "daily" to "每日目标",
        "weekly" to "每周目标",
        "monthly" to "每月目标"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加运动目标") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 目标类型选择
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = goalTypes.find { it.first == goalType }?.second ?: "",
                        onValueChange = { },
                        label = { Text("目标类型") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        goalTypes.forEach { (type, displayName) ->
                            DropdownMenuItem(
                                text = { Text(displayName) },
                                onClick = {
                                    goalType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 目标时长
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("目标时长（分钟）") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 目标距离
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("目标距离（公里）") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 目标卡路里
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("目标卡路里") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val durationInt = duration.toIntOrNull() ?: 0
                    val distanceFloat = distance.toFloatOrNull() ?: 0f
                    val caloriesInt = calories.toIntOrNull() ?: 0
                    onConfirm(goalType, durationInt, distanceFloat, caloriesInt)
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}