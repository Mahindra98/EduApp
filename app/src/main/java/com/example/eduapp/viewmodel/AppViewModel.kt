package com.example.eduapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduapp.database.AppDao
import com.example.eduapp.database.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AppViewModel(private val dao: AppDao) : ViewModel() {

    val users: Flow<List<User>> = dao.getAllUsers()

    // Settings State
    var isSoundEnabled by mutableStateOf(value = true)
    var isDarkMode by mutableStateOf(false)
    var showAnswerAfterWrong by mutableStateOf(true)
    var selectedLanguage by mutableStateOf("English")

    fun addUser(username: String, level: String = "1", score: Int = 0) {
        viewModelScope.launch {
            val user = User(username = username, level = level, score = score)
            dao.insert(user)
        }
    }

    fun clearUsers() {
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
}
