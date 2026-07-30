package com.example.eduapp.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room
import com.example.eduapp.database.AppDatabase
import com.example.eduapp.viewmodel.AppViewModel
import com.example.eduapp.viewmodel.AppViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreScreen(currentContext: Context, navController: NavHostController, modifier: Modifier = Modifier) {
    val backgroundColor = Color(0xFF0D1B3E)
    val cardBgColor = Color(0xFF162A5A)
    val accentColor = Color(0xFFFFB300)

    val db = remember {
        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    val viewModel: AppViewModel = viewModel(
        factory = remember { AppViewModelFactory(db.appDao()) }
    )

    val users by viewModel.users.collectAsStateWithLifecycle(initialValue = emptyList())
    
    // Sort users to get the most recent entry
    val latestUser = users.maxByOrNull { it.id }
    val latestScore = latestUser?.score ?: 0
    
    // Dynamically calculate total possible score for the feedback section
    val totalQuestionsForLevel = remember(latestUser?.level) {
        try {
            val level = latestUser?.level ?: "1"
            currentContext.assets.list(level)?.count { it.endsWith(".png") || it.endsWith(".jpg") } ?: 0
        } catch (_: Exception) {
            0
        }
    }
    val totalPossible = totalQuestionsForLevel * 10
    
    // Feedback logic based on percentage
    val percentage = if (totalPossible > 0) (latestScore.toFloat() / totalPossible) * 100 else 0f
    val feedbackMessage = when {
        percentage >= 100 -> "Perfect! You are a genius! 🌟"
        percentage >= 80 -> "Amazing! You have a sharp mind! 👍"
        percentage >= 50 -> "Good effort! Keep practicing. 💪"
        else -> "Don't give up! Keep going. ✨"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Summary", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor)
            )
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            if (latestUser != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "WELL DONE, ${latestUser.username.uppercase()}!",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "$latestScore / $totalPossible",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Text(
                text = "Leaderboard",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(users.sortedByDescending { it.score }) { user ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = user.username, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Level ${user.level}", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            }
                            Text(
                                text = "${user.score} pts",
                                color = accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate("landing") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("PLAY AGAIN", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        }
    }
}
