package com.example.eduapp.screen

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.eduapp.database.AppDatabase
import com.example.eduapp.viewmodel.AppViewModel
import com.example.eduapp.viewmodel.AppViewModelFactory

@Composable
fun TestDBScreen(currentContext: Context, modifier: Modifier = Modifier) {
    // 1. Use remember to avoid rebuilding the database and factory on every recomposition
    val db = remember {
        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // 2. The ViewModel will now be correctly scoped and won't be recreated unnecessarily
    val viewModel: AppViewModel = viewModel(
        factory = remember { AppViewModelFactory(db.appDao()) }
    )

    val users by viewModel.users.collectAsStateWithLifecycle(initialValue = emptyList())

    var name by remember { mutableStateOf("") }

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.addUser(name)
                        name = ""
                    }
                },
                enabled = name.isNotBlank() // 3. Disable button if input is empty
            ) {
                Text("Add User")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                viewModel.clearUsers()
            }) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(users) { user ->
                Text(
                    text = "ID: ${user.id}, ${user.username}, score=${user.score}, level=${user.level}",
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
