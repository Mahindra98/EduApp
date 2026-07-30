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
        } catch (e: Exception) {
            null
        }
    }
    
    val imageBitmap = rememberAssetImage(imagePath ?: "")

    Scaffold(
        topBar = { TopAppBar(title = { Text("Game - Level $level") }) }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Hello, $userName!",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Level $level Quiz",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Quiz Image for Level $level",
                    modifier = Modifier.size(300.dp)
                )
            } else {
                Text(
                    text = "Loading quiz content from folder '$level'...",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "(Tried path: $imagePath)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
