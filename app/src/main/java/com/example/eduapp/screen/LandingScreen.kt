package com.example.eduapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.eduapp.viewmodel.AppViewModel

/**
 * The entry screen of the application where users enter their name and select difficulty.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(navController: NavHostController, viewModel: AppViewModel, modifier: Modifier = Modifier) {
    // State management for user input and level selection, surviving configuration changes
    var name by rememberSaveable { mutableStateOf("") }
    var selectedLevel by rememberSaveable { mutableStateOf("1") }

    // Dynamic theme colors based on dark mode setting
    val backgroundColor = if (viewModel.isDarkMode) Color(0xFF050B18) else Color(0xFF0D1B3E)
    val cardBgColor = if (viewModel.isDarkMode) Color(0xFF0D162B) else Color(0xFF162A5A)
    val accentColor = Color(0xFFFFB300)
    val secondaryCardColor = if (viewModel.isDarkMode) Color(0xFF1A2A4E) else Color(0xFF2E4D9C)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        // Main scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top settings button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = { navController.navigate("setting") },
                        modifier = Modifier
                            .background(secondaryCardColor, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                    Text("Settings", color = Color.White, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Application branding
            Text(
                text = "CALC",
                fontSize = 60.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                lineHeight = 50.sp
            )
            Text(
                text = "QUIZ",
                fontSize = 70.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                lineHeight = 60.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "> Solve. Learn. Score! <",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            // User Identification Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, secondaryCardColor, RoundedCornerShape(16.dp))
                    .background(cardBgColor, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF638CFF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enter Your Name", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Type your name...", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Difficulty selection header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏆", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Choose Your Level", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level selection grid (using Row with weights)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LevelCard(
                    level = "1",
                    title = "Novice",
                    desc = "Perfect for getting started!",
                    badge = "Beginner Friendly",
                    icon = "🌱",
                    color = Color(0xFF4CAF50),
                    isSelected = selectedLevel == "1",
                    isDarkMode = viewModel.isDarkMode,
                ) {
                    selectedLevel = "1"
                }
                LevelCard(
                    level = "2",
                    title = "Adept",
                    desc = "Ready for a challenge!",
                    badge = "Build Your Skills",
                    icon = "🏔️",
                    color = Color(0xFF2196F3),
                    isSelected = selectedLevel == "2",
                    isDarkMode = viewModel.isDarkMode,
                ) {
                    selectedLevel = "2"
                }
                LevelCard(
                    level = "3",
                    title = "Master",
                    desc = "For true calculation champions!",
                    badge = "Expert Level",
                    icon = "🏆",
                    color = Color(0xFF9C27B0),
                    isSelected = selectedLevel == "3",
                    isDarkMode = viewModel.isDarkMode,
                ) {
                    selectedLevel = "3"
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Action button to trigger quiz start
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        // Navigate to GameScreen passing selected parameters
                        navController.navigate("game/$name/$selectedLevel")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    disabledContainerColor = accentColor.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                enabled = name.isNotBlank()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(if (name.isNotBlank()) Color.White else Color.White.copy(alpha = 0.5f), CircleShape)
                            .size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accentColor)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("START QUIZ", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/**
 * UI Component for a single level selection card.
 */
@Composable
fun RowScope.LevelCard(
    level: String,
    title: String,
    desc: String,
    badge: String,
    icon: String,
    color: Color,
    isSelected: Boolean,
    isDarkMode: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .border(
                width = if (isSelected) 4.dp else 2.dp,
                color = if (isSelected) color else color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) color.copy(alpha = 0.2f) else if (isDarkMode) Color(0xFF262626) else Color(0xFFE3F2FD)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Visual icon for level
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Level $level", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(title, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                desc,
                color = Color.DarkGray,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                minLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Promotional badge for level
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color, RoundedCornerShape(8.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(badge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
