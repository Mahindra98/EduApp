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

/**
 * Central state management class for the application.
 * Survives configuration changes and manages communication between the UI and the Database.
 */
class AppViewModel(private val dao: AppDao) : ViewModel() {

    // Reactive stream of user records from the local database
    val users: Flow<List<User>> = dao.getAllUsers()

    // Persistent application-wide settings state
    var isSoundEnabled by mutableStateOf(value = true)
    var isDarkMode by mutableStateOf(value = false)
    var showAnswerAfterWrong by mutableStateOf(true)
    var selectedLanguage by mutableStateOf("English")

    /**
     * Persists a new quiz completion record to the database.
     */
    fun addUser(username: String, level: String = "1", score: Int = 0) {
        viewModelScope.launch {
            val user = User(username = username, level = level, score = score)
            dao.insert(user)
        }
    }

    /**
     * Updates an existing user record in the database.
     */
    fun updateUser(user: User) {
        viewModelScope.launch {
            dao.update(user)
        }
    }

    /**
     * Deletes a specific user record.
     */
    fun deleteUser(user: User) {
        viewModelScope.launch {
            dao.delete(user)
        }
    }

    /**
     * Wipes all user records and scores from the database.
     */
    fun clearUsers() {
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
}
