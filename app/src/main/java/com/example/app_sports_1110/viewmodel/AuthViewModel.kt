package com.example.app_sports_1110.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.data.UserPreferences
import com.example.app_sports_1110.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: Int, val username: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val context: Context,
    private val userPreferences: UserPreferences,
    private val databaseProvider: DatabaseProvider
) : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState
    
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val userDao = databaseProvider.getDatabase(context).userDao()
                val user = userDao.getUser(username, password)
                
                if (user != null) {
                    userPreferences.saveUser(user.id, user.username)
                    _authState.value = AuthState.Success(user.id, user.username)
                } else {
                    _authState.value = AuthState.Error("用户名或密码错误")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("登录失败: ${e.message}")
            }
        }
    }
    
    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val userDao = databaseProvider.getDatabase(context).userDao()
                val existingUser = userDao.getUserByUsername(username)
                if (existingUser != null) {
                    _authState.value = AuthState.Error("用户名已存在")
                    return@launch
                }
                
                // 创建新用户
                val newUser = User(
                    username = username,
                    email = email,
                    password = password
                )
                
                val userId = userDao.insertUser(newUser).toInt()
                userPreferences.saveUser(userId, username)
                _authState.value = AuthState.Success(userId, username)
            } catch (e: Exception) {
                _authState.value = AuthState.Error("注册失败: ${e.message}")
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            userPreferences.clearUser()
            _authState.value = AuthState.Idle
        }
    }
}