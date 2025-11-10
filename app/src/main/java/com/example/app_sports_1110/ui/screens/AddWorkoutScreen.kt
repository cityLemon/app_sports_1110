package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app_sports_1110.viewmodel.WorkoutViewModel
import com.example.app_sports_1110.data.UserPreferences
import com.example.app_sports_1110.data.DatabaseProvider
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreen(
    modifier: Modifier = Modifier,
    onWorkoutAdded: () -> Unit,
    workoutViewModel: WorkoutViewModel? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userPreferences = remember { UserPreferences(context) }
    val viewModel: WorkoutViewModel = workoutViewModel ?: viewModel {
        WorkoutViewModel(context, DatabaseProvider)
    }
    
    var workoutType by remember { mutableStateOf("跑步") }
    var duration by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val userId by userPreferences.userId.collectAsState(initial = null)
    
    val workoutTypes = listOf("跑步", "骑行", "游泳", "健身", "瑜伽", "其他")
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "添加运动记录",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        errorMessage?.let {
            Text(
                text = it,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        // 运动类型选择
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = workoutType,
                onValueChange = { },
                label = { Text("运动类型") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                workoutTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = { 
                            workoutType = type
                            expanded = false
                        }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 运动时长
        OutlinedTextField(
            value = duration,
            onValueChange = { duration = it },
            label = { Text("运动时长（分钟）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 运动距离
        OutlinedTextField(
            value = distance,
            onValueChange = { distance = it },
            label = { Text("运动距离（公里，可选）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 消耗卡路里
        OutlinedTextField(
            value = calories,
            onValueChange = { calories = it },
            label = { Text("消耗卡路里（可选）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 备注
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("备注（可选）") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                when {
                    duration.isBlank() -> errorMessage = "请输入运动时长"
                    duration.toIntOrNull() == null || duration.toInt() <= 0 -> errorMessage = "请输入有效的运动时长"
                    distance.isNotBlank() && distance.toFloatOrNull() == null -> errorMessage = "请输入有效的运动距离"
                    calories.isNotBlank() && calories.toIntOrNull() == null -> errorMessage = "请输入有效的卡路里数值"
                    else -> {
                        isLoading = true
                        errorMessage = null
                        // 调用ViewModel保存运动记录
                        scope.launch {
                            val currentUserId = userId
                            if (currentUserId != null) {
                                viewModel.addWorkout(
                                    userId = currentUserId,
                                    workoutType = workoutType,
                                    duration = duration.toInt(),
                                    distance = distance.toFloatOrNull(),
                                    calories = calories.toIntOrNull(),
                                    notes = notes
                                )
                                onWorkoutAdded()
                            } else {
                                errorMessage = "用户未登录"
                                isLoading = false
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "保存中..." else "保存记录")
        }
    }
}