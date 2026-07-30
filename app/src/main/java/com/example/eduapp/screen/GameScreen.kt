package com.example.eduapp.screen

import android.content.Context

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.material3.Button

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.Scaffold

import androidx.compose.material3.Text

import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.eduapp.helper.rememberAssetImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    userName: String,
    level: String,
    modifier: Modifier = Modifier
) {
    // Dynamically find the first image in the level folder
    val imagePath = remember(level) {
        try {
            val files = currentContext.assets.list(level)
            // Filter for image files (png or jpg) and pick the first one
            val firstImage = files?.firstOrNull { it.endsWith(".png") || it.endsWith(".jpg") }
            if (firstImage != null) "$level/$firstImage" else null
        } catch (ignored: Exception) {
            null
        }
    }

    // Extraction: level02_pic01_31.jpg -> 31
    val correctAnswer = remember(imagePath) {
        imagePath?.substringBeforeLast(".")?.substringAfterLast("_") ?: ""
    }

    val imageBitmap = rememberAssetImage(imagePath ?: "")

    var userAnswer by remember { mutableStateOf("") }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Game - Level $level") }) }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hello, $userName!",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Score: $score",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Level $level Quiz",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Quiz Image for Level $level",
                    modifier = Modifier.size(250.dp)
                )
            } else {
                Text(
                    text = "Loading quiz content...",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = userAnswer,
                onValueChange = { userAnswer = it },
                label = { Text("Enter your answer") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (userAnswer.trim().equals(correctAnswer, ignoreCase = true)) {
                        score += 10
                        feedback = "Correct! +10 points"
                    } else {
                        feedback = "Incorrect. Try again!"
                    }
                    userAnswer = ""
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = userAnswer.isNotBlank() && imageBitmap != null
            ) {
                Text("Submit Answer")
            }

            if (feedback.isNotBlank()) {
                Text(
                    text = feedback,
                    modifier = Modifier.padding(top = 8.dp),
                    color = if (feedback.startsWith("Correct")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { navController.navigate("score") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Finish Quiz")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors()
            ) {
                Text("Back to Menu")
            }
        }
    }
}
