package com.example.app_sports_1110.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Add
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
fun TimerScreen(
    navController: NavController
) {
    var isRunning by remember { mutableStateOf(false) }
    var timeElapsed by remember { mutableStateOf(0L) }
    var totalDistance by remember { mutableStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var workoutType by remember { mutableStateOf("跑步") }
    var expanded by remember { mutableStateOf(false) }
    
    val workoutTypes = listOf("跑步", "骑行", "游泳", "健身", "其他")
    
    // 格式化时间显示
    fun formatTime(millis: Long): String {
        val hours = millis / 3600000
        val minutes = (millis % 3600000) / 60000
        val seconds = (millis % 60000) / 1000
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
    
    // 计时器协程
    LaunchedEffect(isRunning, isPaused) {
        if (isRunning && !isPaused) {
            val startTime = System.currentTimeMillis() - timeElapsed
            while (isRunning && !isPaused) {
                delay(100)
                timeElapsed = System.currentTimeMillis() - startTime
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("运动计时器") },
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
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 时间显示
            Text(
                text = formatTime(timeElapsed),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 24.dp)
            )
            
            // 距离显示
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "距离",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "%.2f 公里".format(totalDistance),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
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
                            !isRunning -> {
                                isRunning = true
                                isPaused = false
                                timeElapsed = 0
                                totalDistance = 0f
                            }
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
                
                // 停止按钮
                Button(
                    onClick = {
                        if (isRunning) {
                            isRunning = false
                            isPaused = false
                            // 这里可以添加保存运动记录的代码
                        }
                    },
                    enabled = isRunning,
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
                    Text("停止")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 距离控制
            if (isRunning) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { totalDistance -= 0.1f },
                            enabled = totalDistance > 0f
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "减少距离")
                        }
                        
                        Text(
                            text = "%.2f 公里".format(totalDistance),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Medium
                        )
                        
                        IconButton(
                            onClick = { totalDistance += 0.1f }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "增加距离")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 提示信息
            if (!isRunning && timeElapsed == 0L) {
                Text(
                    text = "选择运动类型并点击开始按钮",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}