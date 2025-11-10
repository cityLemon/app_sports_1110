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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountdownScreen(
    navController: NavController
) {
    var targetMinutes by remember { mutableStateOf(5) }
    var targetSeconds by remember { mutableStateOf(0) }
    var timeRemaining by remember { mutableStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }
    
    val workoutTypes = listOf("HIIT训练", "间歇跑", "休息", "拉伸", "其他")
    var selectedWorkout by remember { mutableStateOf(workoutTypes[0]) }
    var expanded by remember { mutableStateOf(false) }
    
    // 格式化时间显示
    fun formatTime(millis: Long): String {
        val minutes = millis / 60000
        val seconds = (millis % 60000) / 1000
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    // 倒计时协程
    fun startCountdown() {
        if (timeRemaining <= 0) {
            timeRemaining = (targetMinutes * 60 + targetSeconds) * 1000L
        }
        
        isRunning = true
        isPaused = false
        
        countdownJob?.cancel()
        countdownJob = CoroutineScope(Dispatchers.Main).launch {
            while (timeRemaining > 0 && isRunning) {
                if (!isPaused) {
                    delay(100)
                    timeRemaining -= 100
                }
            }
            
            if (timeRemaining <= 0) {
                // 倒计时结束
                isRunning = false
                // 这里可以添加提醒功能
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("倒计时训练") },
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
            // 训练类型选择
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedWorkout,
                    onValueChange = { },
                    label = { Text("训练类型") },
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
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 倒计时显示
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (timeRemaining > 0 && !isPaused) {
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
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (timeRemaining > 0) formatTime(timeRemaining) else "00:00",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (timeRemaining > 0) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    if (timeRemaining <= 0 && targetMinutes > 0) {
                        Text(
                            text = "时间到！",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 目标时间设置（仅在不运行时显示）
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
                            text = "设置目标时间",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 分钟设置
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("分钟", style = MaterialTheme.typography.labelMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { 
                                        if (targetMinutes > 0) targetMinutes-- 
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "减少分钟")
                                    }
                                    Text(
                                        text = targetMinutes.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(onClick = { targetMinutes++ }) {
                                        Icon(Icons.Default.Add, contentDescription = "增加分钟")
                                    }
                                }
                            }
                            
                            // 秒钟设置
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("秒钟", style = MaterialTheme.typography.labelMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { 
                                        if (targetSeconds > 0) targetSeconds-- 
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "减少秒钟")
                                    }
                                    Text(
                                        text = targetSeconds.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(onClick = { 
                                        if (targetSeconds < 59) targetSeconds++ 
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = "增加秒钟")
                                    }
                                }
                            }
                        }
                    }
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
                            !isRunning -> startCountdown()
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
                        countdownJob?.cancel()
                        isRunning = false
                        isPaused = false
                        timeRemaining = 0
                        targetMinutes = 5
                        targetSeconds = 0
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
            
            // 提示信息
            if (!isRunning && timeRemaining == 0L) {
                Text(
                    text = "设置目标时间并点击开始按钮",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            } else if (isPaused) {
                Text(
                    text = "倒计时已暂停",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}