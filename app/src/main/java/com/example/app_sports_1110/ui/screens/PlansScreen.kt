package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.app_sports_1110.model.ExercisePlan
import com.example.app_sports_1110.viewmodel.ExercisePlanViewModel
import com.example.app_sports_1110.viewmodel.PlanState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(
    navController: NavController,
    planViewModel: ExercisePlanViewModel? = null
) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val databaseProvider = remember { DatabaseProvider }
    
    val viewModel = planViewModel ?: viewModel {
        ExercisePlanViewModel(context, databaseProvider)
    }
    
    val planState by viewModel.planState.collectAsState()
    val activePlans by viewModel.activePlans.collectAsState()
    val userId by userPreferences.userId.collectAsState(initial = null)
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<ExercisePlan?>(null) }
    
    LaunchedEffect(userId) {
        userId?.let {
            viewModel.loadActivePlans(it)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("运动计划") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "添加计划")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (planState) {
            is PlanState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is PlanState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (planState as PlanState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                if (activePlans.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无运动计划\n点击右上角添加新计划",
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
                        items(activePlans) { plan ->
                            PlanCard(
                                plan = plan,
                                onDeleteClick = { showDeleteDialog = plan }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
    
    if (showAddDialog) {
        AddPlanDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { planName, workoutType, duration, distance, calories, frequency, difficulty, description ->
                userId?.let {
                    viewModel.addPlan(it, planName, workoutType, duration, distance, calories, frequency, difficulty, description)
                }
                showAddDialog = false
            }
        )
    }
    
    showDeleteDialog?.let { plan ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除计划") },
            text = { Text("确定要删除这个计划吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deactivatePlan(plan.id, plan.userId)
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
fun PlanCard(
    plan: ExercisePlan,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.planName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${plan.workoutType} - ${plan.difficulty}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 目标信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PlanMetric("时长", "${plan.targetDuration}分钟")
                PlanMetric("距离", "${plan.targetDistance}公里")
                PlanMetric("卡路里", "${plan.targetCalories}")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 频率信息
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "频率: ${plan.frequency}",
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            if (plan.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = plan.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun PlanMetric(label: String, value: String) {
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
fun AddPlanDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Float, Int, String, String, String) -> Unit
) {
    var planName by remember { mutableStateOf("") }
    var workoutType by remember { mutableStateOf("跑步") }
    var duration by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("3次/周") }
    var difficulty by remember { mutableStateOf("中级") }
    var description by remember { mutableStateOf("") }
    var expandedType by remember { mutableStateOf(false) }
    var expandedDifficulty by remember { mutableStateOf(false) }
    
    val workoutTypes = listOf("跑步", "骑行", "游泳", "健身", "瑜伽", "其他")
    val difficulties = listOf("初级", "中级", "高级")
    val frequencies = listOf("1次/周", "2次/周", "3次/周", "4次/周", "5次/周", "每天")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加运动计划") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // 计划名称
                OutlinedTextField(
                    value = planName,
                    onValueChange = { planName = it },
                    label = { Text("计划名称") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 运动类型选择
                ExposedDropdownMenuBox(
                    expanded = expandedType,
                    onExpandedChange = { expandedType = !expandedType }
                ) {
                    OutlinedTextField(
                        value = workoutType,
                        onValueChange = { },
                        label = { Text("运动类型") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) }
                    )
                    ExposedDropdownMenu(
                        expanded = expandedType,
                        onDismissRequest = { expandedType = false }
                    ) {
                        workoutTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    workoutType = type
                                    expandedType = false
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
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 频率选择
                ExposedDropdownMenuBox(
                    expanded = false,
                    onExpandedChange = { }
                ) {
                    OutlinedTextField(
                        value = frequency,
                        onValueChange = { frequency = it },
                        label = { Text("频率") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = false
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 难度选择
                ExposedDropdownMenuBox(
                    expanded = expandedDifficulty,
                    onExpandedChange = { expandedDifficulty = !expandedDifficulty }
                ) {
                    OutlinedTextField(
                        value = difficulty,
                        onValueChange = { },
                        label = { Text("难度") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty) }
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDifficulty,
                        onDismissRequest = { expandedDifficulty = false }
                    ) {
                        difficulties.forEach { diff ->
                            DropdownMenuItem(
                                text = { Text(diff) },
                                onClick = {
                                    difficulty = diff
                                    expandedDifficulty = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 描述
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("描述（可选）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val durationInt = duration.toIntOrNull() ?: 0
                    val distanceFloat = distance.toFloatOrNull() ?: 0f
                    val caloriesInt = calories.toIntOrNull() ?: 0
                    onConfirm(planName, workoutType, durationInt, distanceFloat, caloriesInt, frequency, difficulty, description)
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