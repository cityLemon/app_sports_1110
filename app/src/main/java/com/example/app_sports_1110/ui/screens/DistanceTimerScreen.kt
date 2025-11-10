package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistanceTimerScreen(
    navController: NavController
) {
    var targetDistance by remember { mutableStateOf(1.0f) } // 目标距离（公里）
    var currentDistance by remember { mutableStateOf(0.0f) } // 当前距离（公里）
    var elapsedTime by remember { mutableStateOf(0L) } // 已用时间（毫秒）
    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var timerJob by remember { mutableStateOf<Job?>(null) }
    
    val workoutTypes = listOf("跑步", "骑行", "步行", "游泳", "其他")
    var selectedWorkout by remember { mutableStateOf(workoutTypes[0]) }
    var expanded by remember { mutableStateOf(false) }
    
    // 计算配速（分钟/公里）
    fun calculatePace(): String {
        if (currentDistance <= 0 || elapsedTime <= 0) return "--:--"
        val pace = elapsedTime.toFloat() / currentDistance // 毫秒/公里
        val minutes = (pace / 60000).toInt()
        val seconds = ((pace % 60000) / 1000).toInt()
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    // 模拟距离增加（可以根据实际需求接入GPS或传感器）
    fun simulateDistance() {
        // 这里使用简单的模拟，实际应用中应该接入真实的GPS数据
        if (isRunning && !isPaused) {
            // 根据不同运动类型模拟不同的速度
            val speed = when (selectedWorkout) {
                "跑步" -> 8.0f // 8 km/h
                "骑行" -> 20.0f // 20 km/h
                "步行" -> 5.0f // 5 km/h
                "游泳" -> 2.0f // 2 km/h
                else -> 6.0f // 默认6 km/h
            }
            
            // 每100ms更新一次距离
            currentDistance += (speed / 36000f) // speed/36000 = speed/3600/10 (每100ms的距离)
            
            // 检查是否达到目标距离
            if (currentDistance >= targetDistance) {
                // 达到目标，停止计时
                isRunning = false
                isPaused = false
                timerJob?.cancel()
            }
        }
    }
    
    // 开始计时
    fun startTimer() {
        isRunning = true
        isPaused = false
        
        timerJob?.cancel()
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            while (isRunning && currentDistance < targetDistance) {
                if (!isPaused) {
                    delay(100) // 每100ms更新一次
                    elapsedTime += 100
                    simulateDistance()
                }
            }
        }
    }
    
    // 停止计时
    fun stopTimer() {
        timerJob?.cancel()
        isRunning = false
        isPaused = false
    }
    
    // 重置计时
    fun resetTimer() {
        stopTimer()
        elapsedTime = 0L
        currentDistance = 0.0f
    }
    
    // 格式化时间显示
    fun formatTime(millis: Long): String {
        val hours = millis / 3600000
        val minutes = (millis % 3600000) / 60000
        val seconds = (millis % 60000) / 1000
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("距离计时") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 运动类型选择
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedWorkout,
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
                                selectedWorkout = type
                                expanded = false
                                // 重置计时器以应用新的速度设置
                                if (!isRunning) {
                                    resetTimer()
                                }
                            }
                        )
                    }
                }
            }
            
            // 目标距离设置（仅在不运行时显示）
            if (!isRunning) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "设置目标距离",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 减少距离
                            IconButton(onClick = { 
                                if (targetDistance > 0.1f) targetDistance -= 0.1f 
                            }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "减少距离")
                            }
                            
                            // 距离显示
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = String.format("%.1f", targetDistance),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "公里",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            
                            // 增加距离
                            IconButton(onClick = { targetDistance += 0.1f }) {
                                Icon(Icons.Default.Add, contentDescription = "增加距离")
                            }
                        }
                        
                        // 快速设置按钮
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(1.0f, 3.0f, 5.0f, 10.0f).forEach { distance ->
                                OutlinedButton(
                                    onClick = { targetDistance = distance },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Text("${distance}km")
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 主要数据显示
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isRunning && !isPaused) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else if (isPaused) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 距离显示
                    Text(
                        text = String.format("%.2f", currentDistance),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (isRunning) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = "公里 / ${String.format("%.1f", targetDistance)} 公里",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isRunning) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    // 进度条
                    LinearProgressIndicator(
                        progress = { if (targetDistance > 0) (currentDistance / targetDistance).coerceAtMost(1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    
                    // 时间显示
                    Text(
                        text = formatTime(elapsedTime),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (isRunning) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    // 配速显示
                    Text(
                        text = "配速: ${calculatePace()} /km",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isRunning) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 控制按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 开始/暂停按钮
                Button(
                    onClick = {
                        when {
                            !isRunning -> startTimer()
                            isPaused -> {
                                isPaused = false
                            }
                            else -> {
                                isPaused = true
                            }
                        }
                    },
                    modifier = Modifier.size(120.dp, 56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            !isRunning -> "开始"
                            isPaused -> "继续"
                            else -> "暂停"
                        }
                    )
                }
                
                // 停止/重置按钮
                Button(
                    onClick = {
                        resetTimer()
                    },
                    modifier = Modifier.size(120.dp, 56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("重置")
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 状态提示
            if (!isRunning && elapsedTime == 0L) {
                Text(
                    text = "设置目标距离并点击开始按钮",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            } else if (isPaused) {
                Text(
                    text = "计时已暂停",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
            } else if (currentDistance >= targetDistance) {
                Text(
                    text = "恭喜完成目标！",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}